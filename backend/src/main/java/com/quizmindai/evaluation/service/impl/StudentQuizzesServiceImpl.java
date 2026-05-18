package com.quizmindai.evaluation.service.impl;

import com.quizmindai.evaluation.dto.*;
import com.quizmindai.evaluation.entity.*;
import com.quizmindai.evaluation.repository.QuestionEvalRepository;
import com.quizmindai.evaluation.repository.TentativeQuizRepository;
import com.quizmindai.evaluation.repository.UtilisateurEvalRepository;
import com.quizmindai.evaluation.service.EvaluationQuizService;
import com.quizmindai.evaluation.service.StudentQuizzesService;
import com.quizmindai.exception.ResourceNotFoundException;
import com.quizmindai.exception.UnauthorizedAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class StudentQuizzesServiceImpl implements StudentQuizzesService {

    private final EvaluationQuizService evaluationQuizService;
    private final UtilisateurEvalRepository utilisateurRepository;
    private final TentativeQuizRepository tentativeRepository;
    private final QuestionEvalRepository questionRepository;

    public StudentQuizzesServiceImpl(EvaluationQuizService evaluationQuizService,
                                     UtilisateurEvalRepository utilisateurRepository,
                                     TentativeQuizRepository tentativeRepository,
                                     QuestionEvalRepository questionRepository) {
        this.evaluationQuizService = evaluationQuizService;
        this.utilisateurRepository = utilisateurRepository;
        this.tentativeRepository = tentativeRepository;
        this.questionRepository = questionRepository;
    }

    @Override
    public StudentQuizzesResponseDTO getAvailableQuizzes(Long studentId) {
        verifyEtudiant(studentId);
        List<StudentQuizListItemDTO> items = evaluationQuizService.getAllQuizzesForStudents(studentId).stream()
                .map(this::toListItem)
                .collect(Collectors.toList());
        return new StudentQuizzesResponseDTO(studentId, items);
    }

    @Override
    public TentativeQuestionsDTO getTentativeQuestions(Long tentativeId, Long studentId) {
        verifyEtudiant(studentId);
        TentativeQuiz tentative = tentativeRepository.findByIdWithDetails(tentativeId)
                .orElseThrow(() -> new ResourceNotFoundException("TentativeQuiz", tentativeId));

        if (!tentative.getEtudiantId().equals(studentId)) {
            throw new UnauthorizedAccessException("Cette tentative ne vous appartient pas");
        }

        QuizEval quiz = tentative.getQuiz();
        quiz.refreshActif();

        TentativeQuestionsDTO dto = new TentativeQuestionsDTO();
        dto.setTentativeId(tentative.getId());
        dto.setQuizId(quiz.getId());
        dto.setTitre(quiz.getTitre());
        dto.setStatut(tentative.getStatut());
        dto.setDateDebut(tentative.getDateDebut());
        dto.setDureeMinutes(quiz.getDureeMinutes());
        dto.setDeadline(tentative.getDateDebut().plusMinutes(quiz.getDureeMinutes()));
        long elapsedSeconds = java.time.Duration.between(tentative.getDateDebut(), LocalDateTime.now()).getSeconds();
        long totalSeconds = quiz.getDureeMinutes() * 60L;
        dto.setTimeLeftSeconds(Math.max(0L, totalSeconds - elapsedSeconds));
        dto.setQuestions(questionRepository.findByQuiz_IdOrderByIdAsc(quiz.getId()).stream()
                .map(this::toQuestionForStudent)
                .collect(Collectors.toList()));
        return dto;
    }

    @Override
    public SubmitTentativeResultDTO getTentativeResult(Long tentativeId, Long studentId) {
        verifyEtudiant(studentId);
        TentativeQuiz tentative = tentativeRepository.findByIdWithDetails(tentativeId)
                .orElseThrow(() -> new ResourceNotFoundException("TentativeQuiz", tentativeId));

        if (!tentative.getEtudiantId().equals(studentId)) {
            throw new UnauthorizedAccessException("Cette tentative ne vous appartient pas");
        }

        if (tentative.getStatut() == StatutTentative.EN_COURS) {
            throw new IllegalArgumentException("La tentative n'est pas encore terminée");
        }

        List<QuestionEval> questions = questionRepository.findByQuiz_IdOrderByIdAsc(tentative.getQuiz().getId());
        int totalPoints = questions.stream()
                .mapToInt(q -> q.getPoints() != null ? q.getPoints() : 0)
                .sum();

        SubmitTentativeResultDTO result = new SubmitTentativeResultDTO();
        result.setTentativeId(tentative.getId());
        result.setQuizId(tentative.getQuizId());
        result.setStatut(tentative.getStatut());
        result.setScore(tentative.getScore());
        result.setTotalPoints(totalPoints);
        result.setDateFin(tentative.getDateFin());
        return result;
    }

    private void verifyEtudiant(Long studentId) {
        Utilisateur etudiant = utilisateurRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Utilisateur", studentId));
        if (etudiant.getRole() != RoleUtilisateur.ETUDIANT) {
            throw new IllegalArgumentException("L'utilisateur doit être un étudiant");
        }
    }

    private StudentQuizListItemDTO toListItem(QuizDTO quiz) {
        StudentQuizListItemDTO item = new StudentQuizListItemDTO();
        item.setId(quiz.getId());
        item.setTitre(quiz.getTitre());
        item.setDescription(quiz.getDescription());
        item.setDureeMinutes(quiz.getDureeMinutes());
        item.setDateDebut(quiz.getDateDebut());
        item.setActif(quiz.getDateDebut() != null
                && !LocalDateTime.now().isBefore(quiz.getDateDebut())
                && quiz.getDateDebut().plusMinutes(quiz.getDureeMinutes()).isAfter(LocalDateTime.now()));
        return item;
    }

    private QuestionDTO toQuestionForStudent(QuestionEval q) {
        QuestionDTO dto = new QuestionDTO();
        dto.setId(q.getId());
        dto.setTexte(q.getTexte());
        dto.setType(q.getType());
        dto.setOptions(q.getOptions());
        dto.setPoints(q.getPoints());
        dto.setQuizId(q.getQuizId());
        return dto;
    }
}
