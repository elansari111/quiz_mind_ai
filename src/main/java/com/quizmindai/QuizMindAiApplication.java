package com.quizmindai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Point d'entrée de Quiz Mind AI.
 *
 * @EnableScheduling : active le timer WebSocket des examens (ExamWebSocketController)
 */
@SpringBootApplication
@EnableScheduling
public class QuizMindAiApplication {

    public static void main(String[] args) {
        SpringApplication.run(QuizMindAiApplication.class, args);
    }
}
