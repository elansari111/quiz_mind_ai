package com.quizmindai.evaluation.service.impl;

import com.quizmindai.evaluation.dto.*;
import com.quizmindai.evaluation.entity.*;
import com.quizmindai.evaluation.repository.QuestionEvalRepository;
import com.quizmindai.evaluation.repository.QuizEvalRepository;
import com.quizmindai.evaluation.repository.ReponseEtudiantEvalRepository;
import com.quizmindai.evaluation.repository.TentativeQuizRepository;
import com.quizmindai.evaluation.repository.UtilisateurEvalRepository;
import com.quizmindai.evaluation.service.TeacherDashboardService;
import com.quizmindai.evaluation.support.EvalAnswerScoring;
import com.quizmindai.evaluation.support.EvalMonitoringSupport;
import com.quizmindai.exception.ResourceNotFoundException;
import com.quizmindai.exception.UnauthorizedAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class TeacherDashboardServiceImpl implements TeacherDashboardService {

    private final QuizEvalRepository quizRepository;
    private final TentativeQuizRepository tentativeRepository;
    private final UtilisateurEvalRepository utilisateurRepository;
    private final QuestionEvalRepository questionRepository;
    private final ReponseEtudiantEvalRepository reponseRepository;
    private final EvalMonitoringSupport monitoringSupport;

    public TeacherDashboardServiceImpl(QuizEvalRepository quizRepository,
                                       TentativeQuizRepository tentativeRepository,
                                       UtilisateurEvalRepository utilisateurRepository,
                                       QuestionEvalRepository questionRepository,
                                       ReponseEtudiantEvalRepository reponseRepository,
                                       EvalMonitoringSupport monitoringSupport) {
        this.quizRepository = quizRepository;
        this.tentativeRepository = tentativeRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.questionRepository = questionRepository;
        this.reponseRepository = reponseRepository;
        this.monitoringSupport = monitoringSupport;
    }

    @Override
    public List<TeacherQuizSummaryDTO> getQuizzesForProf(Long profId) {
        return quizRepository.findAllByProfesseurId(profId).stream()
                .map(this::toQuizSummary)
                .collect(Collectors.toList());
    }

    @Override
    public TeacherQuizBoardDTO getQuizBoard(Long profId) {
        List<Utilisateur> etudiants = utilisateurRepository.findByRole(RoleUtilisateur.ETUDIANT);
        List<TeacherQuizWithStudentsDTO> quizzes = quizRepository.findAllByProfesseurId(profId).stream()
                .map(quiz -> toQuizWithStudents(quiz, etudiants))
                .collect(Collectors.toList());
        return new TeacherQuizBoardDTO(profId, quizzes);
    }

    @Override
    public List<TentativeAttemptDTO> getAttemptsForQuiz(Long profId, Long quizId) {
        return tentativeRepository.findByQuizIdAndProfesseurId(quizId, profId).stream()
                .map(this::toAttemptDto)
                .collect(Collectors.toList());
    }

    @Override
    public TentativeDetailDTO getTentativeDetail(Long profId, Long tentativeId) {
        TentativeQuiz tentative = tentativeRepository.findByIdAndProfesseurId(tentativeId, profId)
                .orElseThrow(() -> new ResourceNotFoundException("TentativeQuiz", tentativeId));

        List<QuestionEval> questions = questionRepository.findByQuiz_IdOrderByIdAsc(tentative.getQuiz().getId());
        int totalPoints = questions.stream()
                .mapToInt(q -> q.getPoints() != null ? q.getPoints() : 0)
                .sum();

        var savedReponses = reponseRepository.findByTentativeIdWithQuestion(tentativeId).stream()
                .collect(Collectors.toMap(r -> r.getQuestion().getId(), r -> r));

        TentativeDetailDTO dto = new TentativeDetailDTO();
        dto.setTentativeId(tentative.getId());
        dto.setQuizId(tentative.getQuizId());
        dto.setQuizTitre(tentative.getQuiz().getTitre());
        dto.setEtudiantId(tentative.getEtudiantId());
        dto.setEtudiantNom(tentative.getEtudiant().getNom());
        dto.setStatut(tentative.getStatut());
        dto.setScore(tentative.getScore());
        dto.setTotalPoints(totalPoints);
        dto.setDateDebut(tentative.getDateDebut());
        dto.setDateFin(tentative.getDateFin());

        for (QuestionEval q : questions) {
            ReponseEtudiantEval rep = savedReponses.get(q.getId());
            String reponseSoumise = rep != null ? rep.getReponse() : null;
            boolean correct = EvalAnswerScoring.isCorrect(q, reponseSoumise);
            int pointsMax = q.getPoints() != null ? q.getPoints() : 0;

            QuestionFeedbackDTO fb = new QuestionFeedbackDTO();
            fb.setQuestionId(q.getId());
            fb.setTexte(q.getTexte());
            fb.setReponseSoumise(reponseSoumise);
            fb.setReponseCorrecte(q.getReponseCorrecte());
            fb.setCorrect(correct);
            fb.setPointsObtenus(correct ? pointsMax : 0);
            fb.setPointsMax(pointsMax);
            dto.getReponses().add(fb);
        }
        return dto;
    }

    @Override
    public List<QuizLeaderboardEntryDTO> getLeaderboard(Long profId, Long quizId) {
        verifyQuizOwnership(quizId, profId);
        return monitoringSupport.buildLeaderboard(quizId, profId);
    }

    @Override
    public QuizStatisticsDTO getStatistics(Long profId, Long quizId) {
        QuizEval quiz = verifyQuizOwnership(quizId, profId);
        return monitoringSupport.buildStatistics(quiz, profId);
    }

    private QuizEval verifyQuizOwnership(Long quizId, Long profId) {
        QuizEval quiz = quizRepository.findByIdWithProfesseur(quizId)
                .orElseThrow(() -> new ResourceNotFoundException("QuizEval", quizId));
        if (!quiz.getProfesseur().getId().equals(profId)) {
            throw new UnauthorizedAccessException("Ce quiz ne vous appartient pas");
        }
        return quiz;
    }

    private TeacherQuizWithStudentsDTO toQuizWithStudents(QuizEval quiz, List<Utilisateur> etudiants) {
        quiz.refreshActif();
        TeacherQuizWithStudentsDTO dto = new TeacherQuizWithStudentsDTO();
        dto.setId(quiz.getId());
        dto.setTitre(quiz.getTitre());
        dto.setDescription(quiz.getDescription());
        dto.setDureeMinutes(quiz.getDureeMinutes());
        dto.setDateDebut(quiz.getDateDebut());
        dto.setActif(quiz.getActif());

        List<TentativeQuiz> tentatives = tentativeRepository.findByQuizIdAndProfesseurId(
                quiz.getId(), quiz.getProfesseurId());

        for (Utilisateur etudiant : etudiants) {
            Optional<TentativeQuiz> latest = tentatives.stream()
                    .filter(t -> t.getEtudiantId().equals(etudiant.getId()))
                    .max(Comparator.comparing(TentativeQuiz::getDateDebut,
                            Comparator.nullsLast(Comparator.naturalOrder())));

            StudentRowDTO row = new StudentRowDTO();
            row.setEtudiantId(etudiant.getId());
            row.setEtudiantNom(etudiant.getNom());

            if (latest.isEmpty()) {
                row.setStatutCode("PAS_COMMENCE");
                row.setStatutLabel("Pas commencé");
            } else {
                TentativeQuiz t = latest.get();
                row.setTentativeId(t.getId());
                row.setDateDebut(t.getDateDebut());
                row.setDateFin(t.getDateFin());
                row.setScore(t.getScore());
                mapStatut(row, t.getStatut());
            }
            dto.getEtudiants().add(row);
        }
        return dto;
    }

    private void mapStatut(StudentRowDTO row, StatutTentative statut) {
        switch (statut) {
            case EN_COURS -> {
                row.setStatutCode("EN_COURS");
                row.setStatutLabel("En cours");
            }
            case TERMINE -> {
                row.setStatutCode("TERMINE");
                row.setStatutLabel("Terminé");
            }
            case EXPIRE -> {
                row.setStatutCode("EXPIRE");
                row.setStatutLabel("Expiré");
            }
            default -> {
                row.setStatutCode("PAS_COMMENCE");
                row.setStatutLabel("Pas commencé");
            }
        }
    }

    private TeacherQuizSummaryDTO toQuizSummary(QuizEval quiz) {
        quiz.refreshActif();
        TeacherQuizSummaryDTO dto = new TeacherQuizSummaryDTO();
        dto.setId(quiz.getId());
        dto.setTitre(quiz.getTitre());
        dto.setDescription(quiz.getDescription());
        dto.setDureeMinutes(quiz.getDureeMinutes());
        dto.setDateDebut(quiz.getDateDebut());
        dto.setDateCreation(quiz.getDateCreation());
        dto.setActif(quiz.getActif());
        dto.setNombreTentatives((int) tentativeRepository.countByQuiz_Id(quiz.getId()));
        return dto;
    }

    private TentativeAttemptDTO toAttemptDto(TentativeQuiz tentative) {
        TentativeAttemptDTO dto = new TentativeAttemptDTO();
        dto.setTentativeId(tentative.getId());
        dto.setEtudiantId(tentative.getEtudiantId());
        dto.setEtudiantNom(tentative.getEtudiant().getNom());
        dto.setStatut(tentative.getStatut());
        dto.setDateDebut(tentative.getDateDebut());
        dto.setDateFin(tentative.getDateFin());
        dto.setScore(tentative.getScore());
        return dto;
    }
}
