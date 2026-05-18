package com.quizmindai.evaluation.service.impl;

import com.quizmindai.evaluation.dto.QuestionFeedbackDTO;
import com.quizmindai.evaluation.dto.QuizLeaderboardEntryDTO;
import com.quizmindai.evaluation.dto.ReponseDTO;
import com.quizmindai.evaluation.dto.SubmitTentativeResultDTO;
import com.quizmindai.evaluation.dto.TentativeProgressDTO;
import com.quizmindai.evaluation.entity.QuestionEval;
import com.quizmindai.evaluation.entity.ReponseEtudiantEval;
import com.quizmindai.evaluation.entity.StatutTentative;
import com.quizmindai.evaluation.entity.TentativeQuiz;
import com.quizmindai.evaluation.exception.InvalidTabSessionException;
import com.quizmindai.evaluation.exception.QuizDeadlineExceededException;
import com.quizmindai.evaluation.repository.QuestionEvalRepository;
import com.quizmindai.evaluation.repository.ReponseEtudiantEvalRepository;
import com.quizmindai.evaluation.repository.TentativeQuizRepository;
import com.quizmindai.evaluation.service.StudentTentativeService;
import com.quizmindai.evaluation.support.EvalAnswerScoring;
import com.quizmindai.evaluation.support.EvalMonitoringSupport;
import com.quizmindai.evaluation.websocket.QuizWebSocketController;
import com.quizmindai.evaluation.websocket.dto.LeaderboardUpdatedMessage;
import com.quizmindai.evaluation.websocket.dto.StudentDuplicateTabMessage;
import com.quizmindai.evaluation.websocket.dto.StudentFinishedQuizMessage;
import com.quizmindai.evaluation.websocket.dto.StudentProgressMessage;
import com.quizmindai.exception.ResourceNotFoundException;
import com.quizmindai.exception.UnauthorizedAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional
public class StudentTentativeServiceImpl implements StudentTentativeService {

    private final TentativeQuizRepository tentativeRepository;
    private final QuestionEvalRepository questionRepository;
    private final ReponseEtudiantEvalRepository reponseRepository;
    private final QuizWebSocketController webSocketController;
    private final EvalMonitoringSupport monitoringSupport;

    public StudentTentativeServiceImpl(TentativeQuizRepository tentativeRepository,
                                       QuestionEvalRepository questionRepository,
                                       ReponseEtudiantEvalRepository reponseRepository,
                                       QuizWebSocketController webSocketController,
                                       EvalMonitoringSupport monitoringSupport) {
        this.tentativeRepository = tentativeRepository;
        this.questionRepository = questionRepository;
        this.reponseRepository = reponseRepository;
        this.webSocketController = webSocketController;
        this.monitoringSupport = monitoringSupport;
    }

    @Override
    public SubmitTentativeResultDTO submitTentative(Long tentativeId, Long studentId, String tabSessionId,
                                                    List<ReponseDTO> reponses) {
        TentativeQuiz tentative = tentativeRepository.findByIdWithDetails(tentativeId)
                .orElseThrow(() -> new ResourceNotFoundException("TentativeQuiz", tentativeId));

        if (!tentative.getEtudiantId().equals(studentId)) {
            throw new UnauthorizedAccessException("Cette tentative ne vous appartient pas");
        }

        validateTabSession(tentative, tabSessionId);

        if (tentative.getStatut() == StatutTentative.TERMINE) {
            throw new IllegalArgumentException("Cette tentative est déjà terminée");
        }
        if (tentative.getStatut() == StatutTentative.EXPIRE) {
            throw new QuizDeadlineExceededException("Cette tentative a expiré");
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime deadline = tentative.getDateDebut()
                .plusMinutes(tentative.getQuiz().getDureeMinutes());

        if (now.isAfter(deadline)) {
            tentative.setStatut(StatutTentative.EXPIRE);
            tentative.setDateFin(now);
            tentativeRepository.save(tentative);
            throw new QuizDeadlineExceededException(
                    "Soumission refusée : délai dépassé (limite : "
                            + tentative.getQuiz().getDureeMinutes() + " minute(s) après le début)");
        }

        List<QuestionEval> questions = questionRepository.findByQuiz_IdOrderByIdAsc(tentative.getQuiz().getId());
        Map<Long, ReponseDTO> reponsesByQuestion = reponses == null ? Map.of() : reponses.stream()
                .filter(r -> r.getQuestionId() != null)
                .collect(Collectors.toMap(ReponseDTO::getQuestionId, Function.identity(), (a, b) -> b));

        tentative.getReponses().clear();
        int score = 0;
        int totalPoints = 0;
        List<QuestionFeedbackDTO> feedbackList = new ArrayList<>();

        for (QuestionEval question : questions) {
            int pointsMax = question.getPoints() != null ? question.getPoints() : 0;
            totalPoints += pointsMax;

            ReponseDTO reponseDto = reponsesByQuestion.get(question.getId());
            String reponseSoumise = reponseDto != null ? reponseDto.getReponse() : null;
            boolean correct = EvalAnswerScoring.isCorrect(question, reponseSoumise);
            int pointsObtenus = correct ? pointsMax : 0;
            score += pointsObtenus;

            ReponseEtudiantEval savedReponse = new ReponseEtudiantEval();
            savedReponse.setTentative(tentative);
            savedReponse.setQuestion(question);
            savedReponse.setReponse(reponseSoumise);
            tentative.getReponses().add(savedReponse);

            QuestionFeedbackDTO feedback = new QuestionFeedbackDTO();
            feedback.setQuestionId(question.getId());
            feedback.setTexte(question.getTexte());
            feedback.setReponseSoumise(reponseSoumise);
            feedback.setReponseCorrecte(question.getReponseCorrecte());
            feedback.setCorrect(correct);
            feedback.setPointsObtenus(pointsObtenus);
            feedback.setPointsMax(pointsMax);
            feedbackList.add(feedback);
        }

        reponseRepository.saveAll(tentative.getReponses());

        tentative.setDateFin(now);
        tentative.setScore(score);
        tentative.setStatut(StatutTentative.TERMINE);
        TentativeQuiz saved = tentativeRepository.save(tentative);

        Long profId = saved.getQuiz().getProfesseur().getId();
        webSocketController.studentFinishedQuiz(profId, new StudentFinishedQuizMessage(
                saved.getQuizId(),
                saved.getId(),
                saved.getEtudiant().getNom(),
                saved.getDateFin(),
                score,
                totalPoints));

        List<QuizLeaderboardEntryDTO> leaderboard = monitoringSupport.buildLeaderboard(saved.getQuizId(), profId);
        webSocketController.leaderboardUpdated(profId,
                new LeaderboardUpdatedMessage(saved.getQuizId(), leaderboard));

        SubmitTentativeResultDTO result = new SubmitTentativeResultDTO();
        result.setTentativeId(saved.getId());
        result.setQuizId(saved.getQuizId());
        result.setStatut(saved.getStatut());
        result.setScore(score);
        result.setTotalPoints(totalPoints);
        result.setDateFin(saved.getDateFin());
        result.setFeedback(feedbackList);
        int rank = monitoringSupport.resolveRank(saved.getQuizId(), profId, studentId);
        result.setRank(rank > 0 ? rank : null);
        result.setLeaderboardSize(leaderboard.size());
        return result;
    }

    @Override
    public void reportProgress(Long tentativeId, Long studentId, TentativeProgressDTO progress) {
        TentativeQuiz tentative = tentativeRepository.findByIdWithDetails(tentativeId)
                .orElseThrow(() -> new ResourceNotFoundException("TentativeQuiz", tentativeId));
        if (!tentative.getEtudiantId().equals(studentId)) {
            throw new UnauthorizedAccessException("Cette tentative ne vous appartient pas");
        }
        if (tentative.getStatut() != StatutTentative.EN_COURS) {
            return;
        }
        Long profId = tentative.getQuiz().getProfesseur().getId();
        webSocketController.studentProgress(profId, new StudentProgressMessage(
                tentative.getQuizId(),
                tentativeId,
                tentative.getEtudiant().getNom(),
                progress.getAnsweredCount(),
                progress.getTotalQuestions()));
    }

    private void validateTabSession(TentativeQuiz tentative, String tabSessionId) {
        if (tentative.getTabSessionId() == null) {
            return;
        }
        if (tabSessionId == null || !tentative.getTabSessionId().equals(tabSessionId)) {
            webSocketController.studentDuplicateTab(
                    tentative.getQuiz().getProfesseur().getId(),
                    new StudentDuplicateTabMessage(
                            tentative.getQuizId(),
                            tentative.getEtudiant().getNom(),
                            tentative.getId()));
            throw new InvalidTabSessionException(
                    "Soumission refusée : session d'onglet invalide (multi-fenêtre détectée)");
        }
    }
}
