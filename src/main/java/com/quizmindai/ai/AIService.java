package com.quizmindai.ai;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service IA principal utilisant Spring AI + OpenAI GPT-4.
 *
 * Capacités :
 * - Génération de questions QCM / Vrai-Faux / Ouvertes depuis texte ou PDF
 * - Correction automatique et feedback intelligent
 * - Explication de réponses
 */
@Service
public class AIService {

    private static final Logger log = LoggerFactory.getLogger(AIService.class);
    private final ChatClient chatClient;

    public AIService(ChatClient.Builder chatClientBuilder) {
        this.chatClient = chatClientBuilder.build();
    }

    // ─────────────────────────────────────────────────────────────
    // GÉNÉRATION DE QUESTIONS
    // ─────────────────────────────────────────────────────────────

    /**
     * Génère des questions QCM depuis un texte source.
     * @param text    Contenu texte (extrait de PDF ou saisi manuellement)
     * @param nbQuestions Nombre de questions à générer
     * @param difficulty  easy | medium | hard
     * @return JSON string avec les questions générées
     */
    public String generateQCMFromText(String text, int nbQuestions, String difficulty) {
        String prompt = String.format("""
            Tu es un expert pédagogique. À partir du texte suivant, génère exactement %d questions QCM de niveau %s.

            TEXTE SOURCE:
            %s

            FORMAT DE RÉPONSE (JSON strictement) :
            {
              "questions": [
                {
                  "questionText": "...",
                  "type": "MULTIPLE_CHOICE",
                  "points": 1,
                  "answers": [
                    {"text": "...", "isCorrect": true},
                    {"text": "...", "isCorrect": false},
                    {"text": "...", "isCorrect": false},
                    {"text": "...", "isCorrect": false}
                  ],
                  "explanation": "Explication de la bonne réponse..."
                }
              ]
            }

            RÈGLES :
            - Exactement 4 choix par question
            - Une seule bonne réponse par question
            - Questions variées, claires et pédagogiques
            - Réponds UNIQUEMENT avec le JSON, sans texte avant ni après
            """, nbQuestions, difficulty, text.substring(0, Math.min(text.length(), 4000)));

        return callAI(prompt, "generateQCMFromText");
    }

    /**
     * Génère des questions Vrai/Faux depuis un texte source.
     */
    public String generateTrueFalseFromText(String text, int nbQuestions) {
        String prompt = String.format("""
            À partir du texte suivant, génère exactement %d questions Vrai/Faux.

            TEXTE SOURCE:
            %s

            FORMAT JSON :
            {
              "questions": [
                {
                  "questionText": "Affirmation à évaluer...",
                  "type": "TRUE_FALSE",
                  "points": 1,
                  "answers": [
                    {"text": "Vrai", "isCorrect": true/false},
                    {"text": "Faux", "isCorrect": true/false}
                  ],
                  "explanation": "Justification..."
                }
              ]
            }
            Réponds UNIQUEMENT avec le JSON.
            """, nbQuestions, text.substring(0, Math.min(text.length(), 3000)));

        return callAI(prompt, "generateTrueFalseFromText");
    }

    /**
     * Génère des questions ouvertes (essay/short answer) depuis un texte.
     */
    public String generateOpenQuestionsFromText(String text, int nbQuestions) {
        String prompt = String.format("""
            À partir du texte suivant, génère exactement %d questions ouvertes de réflexion.

            TEXTE SOURCE:
            %s

            FORMAT JSON :
            {
              "questions": [
                {
                  "questionText": "Question ouverte...",
                  "type": "SHORT_ANSWER",
                  "points": 2,
                  "expectedAnswer": "Réponse modèle attendue...",
                  "explanation": "Explication pédagogique..."
                }
              ]
            }
            Réponds UNIQUEMENT avec le JSON.
            """, nbQuestions, text.substring(0, Math.min(text.length(), 3000)));

        return callAI(prompt, "generateOpenQuestionsFromText");
    }

    // ─────────────────────────────────────────────────────────────
    // CORRECTION ET FEEDBACK
    // ─────────────────────────────────────────────────────────────

    /**
     * Évalue une réponse ouverte d'étudiant et génère un feedback détaillé.
     */
    public String evaluateOpenAnswer(String question, String studentAnswer,
                                     String expectedAnswer, int maxPoints) {
        String prompt = String.format("""
            Tu es un correcteur pédagogique bienveillant et rigoureux.

            QUESTION : %s
            RÉPONSE ATTENDUE : %s
            RÉPONSE DE L'ÉTUDIANT : %s
            POINTS MAXIMUM : %d

            Évalue la réponse et réponds en JSON :
            {
              "score": <points obtenus entre 0 et %d>,
              "isCorrect": <true si score >= 60%%>,
              "feedback": "Feedback détaillé et encourageant...",
              "pointsToImprove": "Ce que l'étudiant devrait améliorer..."
            }
            Réponds UNIQUEMENT avec le JSON.
            """, question, expectedAnswer, studentAnswer, maxPoints, maxPoints);

        return callAI(prompt, "evaluateOpenAnswer");
    }

    /**
     * Génère un feedback global pour une soumission complète.
     */
    public String generateSubmissionFeedback(String quizTitle, int score,
                                              int maxScore, List<String> wrongQuestions) {
        double percentage = maxScore > 0 ? (double) score / maxScore * 100 : 0;
        String prompt = String.format("""
            Un étudiant a terminé le quiz "%s" avec un score de %d/%d (%.1f%%).

            Questions mal répondues :
            %s

            Génère un feedback motivant et des conseils personnalisés.
            Réponds en JSON :
            {
              "globalFeedback": "Message encourageant...",
              "strengths": "Points forts de l'étudiant...",
              "improvements": "Domaines à améliorer...",
              "studyTips": ["conseil 1", "conseil 2", "conseil 3"]
            }
            """, quizTitle, score, maxScore, percentage,
                String.join("\n- ", wrongQuestions));

        return callAI(prompt, "generateSubmissionFeedback");
    }

    /**
     * Génère une explication détaillée d'une réponse correcte.
     */
    public String explainAnswer(String question, String correctAnswer) {
        String prompt = String.format("""
            Explique de façon claire et pédagogique pourquoi cette réponse est correcte.

            QUESTION : %s
            RÉPONSE CORRECTE : %s

            Fournis une explication en 2-3 phrases, compréhensible par un étudiant.
            Réponds directement avec l'explication, sans JSON.
            """, question, correctAnswer);

        return callAI(prompt, "explainAnswer");
    }

    // ─────────────────────────────────────────────────────────────
    // HELPER
    // ─────────────────────────────────────────────────────────────

    private String callAI(String prompt, String operation) {
        try {
            return chatClient.prompt()
                    .user(prompt)
                    .call()
                    .content();
        } catch (Exception e) {
            log.error("AI operation '{}' failed: {}", operation, e.getMessage());
            return "{\"error\": \"Service IA temporairement indisponible. Réessayez plus tard.\"}";
        }
    }
}
