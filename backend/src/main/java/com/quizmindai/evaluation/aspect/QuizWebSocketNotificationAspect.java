package com.quizmindai.evaluation.aspect;

import com.quizmindai.evaluation.dto.QuizDTO;
import com.quizmindai.evaluation.dto.TentativeQuizDTO;
import com.quizmindai.evaluation.entity.RoleUtilisateur;
import com.quizmindai.evaluation.entity.Utilisateur;
import com.quizmindai.evaluation.repository.QuestionEvalRepository;
import com.quizmindai.evaluation.repository.TentativeQuizRepository;
import com.quizmindai.evaluation.repository.UtilisateurEvalRepository;
import com.quizmindai.evaluation.websocket.QuizWebSocketController;
import com.quizmindai.evaluation.websocket.dto.NewQuizAvailableMessage;
import com.quizmindai.evaluation.websocket.dto.StudentFinishedQuizMessage;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Émet les événements WebSocket après création / soumission de quiz (module eval),
 * sans modifier les implémentations de service existantes.
 */
@Aspect
@Component
public class QuizWebSocketNotificationAspect {

    private final QuizWebSocketController webSocketController;
    private final UtilisateurEvalRepository utilisateurRepository;
    private final TentativeQuizRepository tentativeRepository;
    private final QuestionEvalRepository questionRepository;

    public QuizWebSocketNotificationAspect(QuizWebSocketController webSocketController,
                                           UtilisateurEvalRepository utilisateurRepository,
                                           TentativeQuizRepository tentativeRepository,
                                           QuestionEvalRepository questionRepository) {
        this.webSocketController = webSocketController;
        this.utilisateurRepository = utilisateurRepository;
        this.tentativeRepository = tentativeRepository;
        this.questionRepository = questionRepository;
    }

    @AfterReturning(
            pointcut = "execution(* com.quizmindai.evaluation.service.impl.EvaluationQuizServiceImpl.createQuiz(..))",
            returning = "created")
    public void afterQuizCreated(QuizDTO created) {
        if (created == null || created.getId() == null) {
            return;
        }
        NewQuizAvailableMessage message = new NewQuizAvailableMessage(
                created.getId(),
                created.getTitre(),
                created.getDateDebut(),
                created.getDureeMinutes());

        List<Utilisateur> etudiants = utilisateurRepository.findByRole(RoleUtilisateur.ETUDIANT);
        for (Utilisateur etudiant : etudiants) {
            webSocketController.newQuizAvailable(etudiant.getId(), message);
        }
    }

    @AfterReturning(
            pointcut = "execution(* com.quizmindai.evaluation.service.impl.EvaluationQuizServiceImpl.submitQuiz(..))",
            returning = "result")
    public void afterQuizSubmitted(TentativeQuizDTO result) {
        if (result == null || result.getId() == null) {
            return;
        }
        tentativeRepository.findByIdWithDetails(result.getId()).ifPresent(tentative -> {
            Long profId = tentative.getQuiz().getProfesseur().getId();
            String studentName = tentative.getEtudiant().getNom();
            int totalPoints = computeTotalPoints(result.getQuizId());
            webSocketController.studentFinishedQuiz(profId, new StudentFinishedQuizMessage(
                    result.getQuizId(),
                    result.getId(),
                    studentName,
                    result.getDateFin(),
                    result.getScore(),
                    totalPoints));
        });
    }

    private int computeTotalPoints(Long quizId) {
        return questionRepository.findByQuiz_IdOrderByIdAsc(quizId).stream()
                .mapToInt(q -> q.getPoints() != null ? q.getPoints() : 0)
                .sum();
    }
}
