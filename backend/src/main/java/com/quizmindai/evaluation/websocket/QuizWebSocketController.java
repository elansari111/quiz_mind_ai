package com.quizmindai.evaluation.websocket;

import com.quizmindai.evaluation.websocket.dto.LeaderboardUpdatedMessage;
import com.quizmindai.evaluation.websocket.dto.NewQuizAvailableMessage;
import com.quizmindai.evaluation.websocket.dto.StudentDuplicateTabMessage;
import com.quizmindai.evaluation.websocket.dto.StudentFinishedQuizMessage;
import com.quizmindai.evaluation.websocket.dto.StudentProgressMessage;
import com.quizmindai.evaluation.websocket.dto.StudentStartedQuizMessage;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

/**
 * Envoi de notifications STOMP vers les topics du module évaluation.
 * <ul>
 *   <li>{@code /topic/teacher/{profId}} — début / fin de tentative par un étudiant</li>
 *   <li>{@code /topic/student/{studentId}} — nouveau quiz disponible</li>
 * </ul>
 * La configuration STOMP globale est dans {@link com.quizmindai.websocket.WebSocketConfig}.
 */
@Controller
public class QuizWebSocketController {

    private final SimpMessagingTemplate messagingTemplate;

    public QuizWebSocketController(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void studentStartedQuiz(Long profId, StudentStartedQuizMessage message) {
        messagingTemplate.convertAndSend("/topic/teacher/" + profId, message);
    }

    public void studentFinishedQuiz(Long profId, StudentFinishedQuizMessage message) {
        messagingTemplate.convertAndSend("/topic/teacher/" + profId, message);
    }

    public void newQuizAvailable(Long studentId, NewQuizAvailableMessage message) {
        messagingTemplate.convertAndSend("/topic/student/" + studentId, message);
    }

    public void studentDuplicateTab(Long profId, StudentDuplicateTabMessage message) {
        messagingTemplate.convertAndSend("/topic/teacher/" + profId, message);
    }

    public void studentProgress(Long profId, StudentProgressMessage message) {
        messagingTemplate.convertAndSend("/topic/teacher/" + profId, message);
    }

    public void leaderboardUpdated(Long profId, LeaderboardUpdatedMessage message) {
        messagingTemplate.convertAndSend("/topic/teacher/" + profId, message);
    }
}
