package com.quizmindai;

import io.github.cdimascio.dotenv.Dotenv;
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
        try {
            // 1. Charger backend/.env en PREMIER — priorité maximale (écrase tout)
            Dotenv dotenvLocal = Dotenv.configure()
                    .ignoreIfMalformed()
                    .ignoreIfMissing()
                    .load();
            dotenvLocal.entries().forEach(entry ->
                System.setProperty(entry.getKey(), entry.getValue())
            );

            // 2. Charger le .env racine du monorepo — uniquement pour les clés absentes
            Dotenv dotenvParent = Dotenv.configure()
                    .directory("../")
                    .ignoreIfMalformed()
                    .ignoreIfMissing()
                    .load();
            dotenvParent.entries().forEach(entry -> {
                if (System.getProperty(entry.getKey()) == null) {
                    System.setProperty(entry.getKey(), entry.getValue());
                }
            });
        } catch (Exception e) {
            // Ignorer si aucun fichier .env n'est trouvé, les variables système priment
        }

        SpringApplication.run(QuizMindAiApplication.class, args);
    }
}
