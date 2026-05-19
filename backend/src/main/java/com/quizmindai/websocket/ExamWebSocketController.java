package com.quizmindai.websocket;

import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Controller;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * WebSocket Controller pour les événements temps réel des examens.
 *
 * Topics clients :
 *   /topic/exam/{id}        → événements exam (start/finish/timer)
 *   /topic/notifications    → notifications globales
 *
 * Messages client → serveur :
 *   /app/exam/{id}/join     → un étudiant rejoint la salle d'exam
 *   /app/exam/{id}/submit   → un étudiant soumet sa copie
 */
@Controller
public class ExamWebSocketController {

    private final SimpMessagingTemplate messagingTemplate;

    /** Map examId → secondes restantes (pour le timer) */
    private final ConcurrentHashMap<Long, Integer> examTimers = new ConcurrentHashMap<>();

    public ExamWebSocketController(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    /**
     * Un étudiant rejoint la salle d'attente d'un examen.
     * Client envoie vers : /app/exam/{id}/join
     * Broadcast vers   : /topic/exam/{id}
     */
    @MessageMapping("/exam/{id}/join")
    @SendTo("/topic/exam/{id}")
    public Map<String, Object> studentJoined(
            @DestinationVariable Long id,
            Map<String, Object> payload) {
        return Map.of(
            "event", "STUDENT_JOINED",
            "examId", id,
            "studentName", payload.getOrDefault("studentName", "Anonyme"),
            "timestamp", LocalDateTime.now().toString()
        );
    }

    /**
     * Un étudiant soumet sa copie pendant l'examen.
     * Client envoie vers : /app/exam/{id}/submit
     * Broadcast vers   : /topic/exam/{id}
     */
    @MessageMapping("/exam/{id}/submit")
    @SendTo("/topic/exam/{id}")
    public Map<String, Object> studentSubmitted(
            @DestinationVariable Long id,
            Map<String, Object> payload) {
        return Map.of(
            "event", "STUDENT_SUBMITTED",
            "examId", id,
            "studentName", payload.getOrDefault("studentName", "Anonyme"),
            "timestamp", LocalDateTime.now().toString()
        );
    }

    /**
     * Un étudiant commet une infraction (triche : changement d'onglet, etc.).
     * Client envoie vers : /app/exam/{id}/cheat
     * Broadcast vers   : /topic/exam/{id}
     */
    @MessageMapping("/exam/{id}/cheat")
    @SendTo("/topic/exam/{id}")
    public Map<String, Object> studentCheat(
            @DestinationVariable Long id,
            Map<String, Object> payload) {
        return Map.of(
            "event", "STUDENT_CHEAT_ATTEMPT",
            "examId", id,
            "studentName", payload.getOrDefault("studentName", "Anonyme"),
            "cheatType", payload.getOrDefault("cheatType", "UNKNOWN"),
            "timestamp", LocalDateTime.now().toString()
        );
    }

    /**
     * Démarre le timer d'un examen (appelé par ExamService via startExam).
     */
    public void startTimer(Long examId, int durationSeconds) {
        examTimers.put(examId, durationSeconds);
    }

    /**
     * Timer tick toutes les secondes — broadcast aux clients abonnés.
     * Utilise @Scheduled : nécessite @EnableScheduling sur la classe principale.
     */
    @Scheduled(fixedRate = 1000)
    public void broadcastTimers() {
        examTimers.forEach((examId, secondsLeft) -> {
            if (secondsLeft <= 0) {
                // Temps écoulé → notifier fin automatique
                messagingTemplate.convertAndSend(
                    "/topic/exam/" + examId,
                    Map.of("event", "TIME_UP", "examId", examId)
                );
                examTimers.remove(examId);
            } else {
                // Tick du timer
                messagingTemplate.convertAndSend(
                    "/topic/exam/" + examId,
                    Map.of("event", "TIMER_TICK", "examId", examId, "secondsLeft", secondsLeft)
                );
                examTimers.put(examId, secondsLeft - 1);
            }
        });
    }
}
