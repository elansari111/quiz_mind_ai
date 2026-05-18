package com.quizmindai.websocket;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
public class QuizStompMessageController {

    private final SimpMessagingTemplate messagingTemplate;

    public QuizStompMessageController(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }

    @MessageMapping("/quiz/join")
    @SendTo("/topic/quiz/{quizId}")
    public String handleQuizJoin(@Payload String message) {
        return "User joined: " + message;
    }

    @MessageMapping("/quiz/answer")
    @SendTo("/topic/quiz/{quizId}/answers")
    public String handleQuizAnswer(@Payload String answer) {
        return "Answer received: " + answer;
    }

    @MessageMapping("/quiz/status")
    public void handleQuizStatus(@Payload String status) {
        messagingTemplate.convertAndSend("/topic/quiz/status", status);
    }
}
