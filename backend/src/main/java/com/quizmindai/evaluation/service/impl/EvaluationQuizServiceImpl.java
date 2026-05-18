package com.quizmindai.evaluation.service.impl;

import com.quizmindai.evaluation.dto.*;
import com.quizmindai.evaluation.entity.*;
import com.quizmindai.evaluation.exception.QuizDeadlineExceededException;
import com.quizmindai.evaluation.repository.*;
import com.quizmindai.evaluation.service.EvaluationQuizService;
import com.quizmindai.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional
public class EvaluationQuizServiceImpl implements EvaluationQuizService {

    private final QuizEvalRepository quizRepository;
    private final QuestionEvalRepository questionRepository;
    private final UtilisateurEvalRepository utilisateurRepository;
    private final TentativeQuizRepository tentativeRepository;

    public EvaluationQuizServiceImpl(QuizEvalRepository quizRepository,
                                     QuestionEvalRepository questionRepository,
                                     UtilisateurEvalRepository utilisateurRepository,
                                     TentativeQuizRepository tentativeRepository) {
        this.quizRepository = quizRepository;
        this.questionRepository = questionRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.tentativeRepository = tentativeRepository;
    }

    @Override
    public QuizDTO createQuiz(QuizDTO quizDto) {
        Utilisateur prof = utilisateurRepository.findById(quizDto.getProfesseurId())
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", quizDto.getProfesseurId()));

        if (prof.getRole() != RoleUtilisateur.PROF) {
            throw new IllegalArgumentException("Seul un professeur peut créer un quiz");
        }

        QuizEval quiz = new QuizEval();
        quiz.setTitre(quizDto.getTitre());
        quiz.setDescription(quizDto.getDescription());
        quiz.setDureeMinutes(quizDto.getDureeMinutes());
        quiz.setDateDebut(quizDto.getDateDebut() != null ? quizDto.getDateDebut() : LocalDateTime.now());
        quiz.setDateCreation(LocalDateTime.now());
        quiz.setProfesseur(prof);

        QuizEval savedQuiz = quizRepository.save(quiz);

        if (quizDto.getQuestions() != null) {
            for (QuestionDTO qDto : quizDto.getQuestions()) {
                QuestionEval question = new QuestionEval();
                question.setTexte(qDto.getTexte());
                question.setType(qDto.getType());
                question.setOptions(qDto.getOptions());
                question.setReponseCorrecte(qDto.getReponseCorrecte());
                question.setPoints(qDto.getPoints() != null ? qDto.getPoints() : 1);
                question.setQuiz(savedQuiz);
                savedQuiz.getQuestions().add(question);
            }
        }

        QuizEval persisted = quizRepository.save(savedQuiz);
        return toQuizDto(persisted, true);
    }

    @Override
    @Transactional(readOnly = true)
    public List<QuizDTO> getAllQuizzesForStudents(Long studentId) {
        verifyEtudiant(studentId);
        return quizRepository.findActiveQuizzesForStudent(LocalDateTime.now(), studentId).stream()
                .map(q -> toQuizDto(q, false))
                .collect(Collectors.toList());
    }

    @Override
    public QuizEtudiantDTO getQuizForStudent(Long quizId, Long studentId) {
        verifyEtudiant(studentId);

        QuizEval quiz = quizRepository.findById(quizId)
                .orElseThrow(() -> new ResourceNotFoundException("Quiz", quizId));

        if (quiz.getDateDebut().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Ce quiz n'est pas encore disponible");
        }

        if (tentativeRepository.existsByEtudiant_IdAndQuiz_IdAndStatut(
                studentId, quizId, StatutTentative.TERMINE)) {
            throw new IllegalArgumentException("Vous avez déjà terminé ce quiz");
        }

        Utilisateur etudiant = utilisateurRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", studentId));

        TentativeQuiz tentative = tentativeRepository
                .findByEtudiant_IdAndQuiz_IdAndStatut(studentId, quizId, StatutTentative.EN_COURS)
                .orElseGet(() -> {
                    TentativeQuiz t = new TentativeQuiz();
                    t.setEtudiant(etudiant);
                    t.setQuiz(quiz);
                    t.setDateDebut(LocalDateTime.now());
                    t.setStatut(StatutTentative.EN_COURS);
                    return tentativeRepository.save(t);
                });

        QuizEtudiantDTO dto = new QuizEtudiantDTO();
        dto.setId(quiz.getId());
        dto.setTitre(quiz.getTitre());
        dto.setDescription(quiz.getDescription());
        dto.setDureeMinutes(quiz.getDureeMinutes());
        dto.setDateDebut(quiz.getDateDebut());
        dto.setTentativeId(tentative.getId());
        dto.setTentativeDateDebut(tentative.getDateDebut());

        List<QuestionDTO> questions = questionRepository.findByQuiz_IdOrderByIdAsc(quizId).stream()
                .map(this::toQuestionDtoForStudent)
                .collect(Collectors.toList());
        dto.setQuestions(questions);
        return dto;
    }

    @Override
    public TentativeQuizDTO submitQuiz(Long tentativeId, List<ReponseDTO> reponses) {
        TentativeQuiz tentative = tentativeRepository.findById(tentativeId)
                .orElseThrow(() -> new ResourceNotFoundException("TentativeQuiz", tentativeId));

        if (tentative.getStatut() == StatutTentative.TERMINE) {
            throw new IllegalArgumentException("Cette tentative est déjà terminée");
        }

        LocalDateTime dateFin = LocalDateTime.now();
        LocalDateTime deadline = tentative.getDateDebut()
                .plusMinutes(tentative.getQuiz().getDureeMinutes());

        if (dateFin.isAfter(deadline)) {
            throw new QuizDeadlineExceededException(
                    "Soumission refusée : la durée maximale de " + tentative.getQuiz().getDureeMinutes()
                            + " minute(s) est dépassée");
        }

        Map<Long, QuestionEval> questionsById = questionRepository
                .findByQuiz_IdOrderByIdAsc(tentative.getQuiz().getId()).stream()
                .collect(Collectors.toMap(QuestionEval::getId, Function.identity()));

        int score = 0;
        if (reponses != null) {
            for (ReponseDTO reponse : reponses) {
                QuestionEval question = questionsById.get(reponse.getQuestionId());
                if (question == null) {
                    continue;
                }
                if (isCorrectAnswer(question, reponse.getReponse())) {
                    score += question.getPoints();
                }
            }
        }

        tentative.setDateFin(dateFin);
        tentative.setScore(score);
        tentative.setStatut(StatutTentative.TERMINE);

        return toTentativeDto(tentativeRepository.save(tentative));
    }

    private void verifyEtudiant(Long studentId) {
        Utilisateur etudiant = utilisateurRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", studentId));
        if (etudiant.getRole() != RoleUtilisateur.ETUDIANT) {
            throw new IllegalArgumentException("L'utilisateur doit être un étudiant");
        }
    }

    private boolean isCorrectAnswer(QuestionEval question, String reponseEtudiant) {
        if (reponseEtudiant == null || question.getReponseCorrecte() == null) {
            return false;
        }
        return normalize(reponseEtudiant).equals(normalize(question.getReponseCorrecte()));
    }

    private String normalize(String value) {
        return value.trim().toLowerCase();
    }

    private QuizDTO toQuizDto(QuizEval quiz, boolean includeCorrectAnswers) {
        QuizDTO dto = new QuizDTO();
        dto.setId(quiz.getId());
        dto.setTitre(quiz.getTitre());
        dto.setDescription(quiz.getDescription());
        dto.setDureeMinutes(quiz.getDureeMinutes());
        dto.setDateCreation(quiz.getDateCreation());
        dto.setDateDebut(quiz.getDateDebut());
        dto.setProfesseurId(quiz.getProfesseurId());

        List<QuestionDTO> questions = quiz.getQuestions().stream()
                .map(q -> includeCorrectAnswers ? toQuestionDtoFull(q) : toQuestionDtoForStudent(q))
                .collect(Collectors.toList());
        dto.setQuestions(questions);
        return dto;
    }

    private QuestionDTO toQuestionDtoFull(QuestionEval q) {
        QuestionDTO dto = toQuestionDtoForStudent(q);
        dto.setReponseCorrecte(q.getReponseCorrecte());
        return dto;
    }

    private QuestionDTO toQuestionDtoForStudent(QuestionEval q) {
        QuestionDTO dto = new QuestionDTO();
        dto.setId(q.getId());
        dto.setTexte(q.getTexte());
        dto.setType(q.getType());
        dto.setOptions(q.getOptions());
        dto.setPoints(q.getPoints());
        dto.setQuizId(q.getQuizId());
        return dto;
    }

    private TentativeQuizDTO toTentativeDto(TentativeQuiz tentative) {
        TentativeQuizDTO dto = new TentativeQuizDTO();
        dto.setId(tentative.getId());
        dto.setEtudiantId(tentative.getEtudiantId());
        dto.setQuizId(tentative.getQuizId());
        dto.setDateDebut(tentative.getDateDebut());
        dto.setDateFin(tentative.getDateFin());
        dto.setStatut(tentative.getStatut());
        dto.setScore(tentative.getScore());
        return dto;
    }
}
