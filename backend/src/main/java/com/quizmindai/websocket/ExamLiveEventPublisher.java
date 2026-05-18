package com.quizmindai.websocket;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * Publie les événements temps réel des examens (module principal).
 * Topics : {@code /topic/exam/{examId}}
 */
@Service
public class ExamLiveEventPublisher {

    private final SimpMessagingTemplate messagingTemplate;

    public ExamLiveEventPublisher(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    public void publish(Long examId, String event, Map<String, Object> payload) {
        Map<String, Object> message = new HashMap<>(payload != null ? payload : Map.of());
        message.put("event", event);
        message.put("examId", examId);
        messagingTemplate.convertAndSend("/topic/exam/" + examId, message);
    }
}
