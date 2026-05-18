package com.quizmindai.ai;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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
    private static final ObjectMapper JSON = new ObjectMapper();
    private static final int MAX_AI_ATTEMPTS = 3;
    private static final Pattern RETRY_AFTER_SECONDS = Pattern.compile("retry_after_seconds[\"\\s:]*(\\d+)");
    private static final Pattern JSON_FENCE = Pattern.compile("```(?:json)?\\s*([\\s\\S]*?)```", Pattern.CASE_INSENSITIVE);

    private final OpenRouterClient openRouterClient;
    private final String openAiApiKey;

    public AIService(OpenRouterClient openRouterClient,
                     @Value("${spring.ai.openai.api-key:}") String openAiApiKey) {
        this.openRouterClient = openRouterClient;
        this.openAiApiKey = openAiApiKey;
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
            - Réponds UNIQUEMENT avec le JSON compact (une seule ligne, sans markdown)
            """, nbQuestions, difficulty, text.substring(0, Math.min(text.length(), 3000)));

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
            """, nbQuestions, text.substring(0, Math.min(text.length(), 2500)));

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
        if (openAiApiKey == null || openAiApiKey.isBlank() || openAiApiKey.startsWith("METS_TA")) {
            return jsonError("Clé API non configurée. Renseignez spring.ai.openai.api-key dans application.yml.");
        }

        Exception lastError = null;
        for (int attempt = 1; attempt <= MAX_AI_ATTEMPTS; attempt++) {
            try {
                String raw = openRouterClient.chat(prompt);
                return normalizeAiOutput(raw);
            } catch (OpenRouterClient.OpenRouterException e) {
                lastError = e;
                String detail = errorDetail(e);
                if (attempt < MAX_AI_ATTEMPTS && isTemporaryRateLimit(detail)) {
                    long waitMs = retryAfterMs(detail);
                    log.warn("Rate limit OpenRouter sur '{}' (tentative {}/{}), nouvel essai dans {} ms",
                            operation, attempt, MAX_AI_ATTEMPTS, waitMs);
                    try {
                        Thread.sleep(waitMs);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                    continue;
                }
                break;
            } catch (Exception e) {
                lastError = e;
                break;
            }
        }

        log.error("AI operation '{}' failed", operation, lastError);
        return mapAiError(lastError);
    }

    /** Extrait le JSON utile (sans markdown) et valide qu'il n'est pas vide. */
    private String normalizeAiOutput(String raw) {
        if (raw == null || raw.isBlank()) {
            return jsonError("Réponse IA vide. Réessayez ou changez de modèle dans application.yml.");
        }

        String trimmed = raw.trim();
        Matcher fence = JSON_FENCE.matcher(trimmed);
        if (fence.find()) {
            trimmed = fence.group(1).trim();
        } else if (trimmed.startsWith("```")) {
            trimmed = trimmed.replaceAll("^```[a-zA-Z]*\\s*", "").replaceAll("```\\s*$", "").trim();
        }

        int start = trimmed.indexOf('{');
        int end = trimmed.lastIndexOf('}');
        if (start >= 0 && end > start) {
            trimmed = trimmed.substring(start, end + 1);
        }

        if (trimmed.isBlank()) {
            return jsonError("Réponse IA illisible : " + raw.substring(0, Math.min(raw.length(), 120)));
        }
        return ensureParseableQuestionsJson(trimmed);
    }

    /** Valide le JSON et tente de fermer les accolades si la réponse OpenRouter est tronquée. */
    private String ensureParseableQuestionsJson(String json) {
        if (json.contains("\"error\"")) {
            return json;
        }
        try {
            validateQuestionsNode(JSON.readTree(json));
            return json;
        } catch (JsonProcessingException | IllegalArgumentException e) {
            String repaired = repairTruncatedJson(json);
            try {
                validateQuestionsNode(JSON.readTree(repaired));
                log.warn("JSON IA réparé après troncature (max-tokens)");
                return repaired;
            } catch (JsonProcessingException | IllegalArgumentException e2) {
                return jsonError(
                        "Réponse IA tronquée ou invalide. Réduisez le nombre de questions (ex. 3) ou réessayez.");
            }
        }
    }

    private static void validateQuestionsNode(JsonNode node) {
        if (!node.has("questions") || !node.get("questions").isArray() || node.get("questions").isEmpty()) {
            throw new IllegalArgumentException("questions missing or empty");
        }
    }

    private static String repairTruncatedJson(String json) {
        String trimmed = json.trim();
        int openBraces = 0;
        int openBrackets = 0;
        boolean inString = false;
        boolean escaped = false;
        for (int i = 0; i < trimmed.length(); i++) {
            char c = trimmed.charAt(i);
            if (escaped) {
                escaped = false;
                continue;
            }
            if (c == '\\' && inString) {
                escaped = true;
                continue;
            }
            if (c == '"') {
                inString = !inString;
                continue;
            }
            if (inString) {
                continue;
            }
            if (c == '{') {
                openBraces++;
            } else if (c == '}') {
                openBraces = Math.max(0, openBraces - 1);
            } else if (c == '[') {
                openBrackets++;
            } else if (c == ']') {
                openBrackets = Math.max(0, openBrackets - 1);
            }
        }
        StringBuilder sb = new StringBuilder(trimmed);
        if (inString) {
            sb.append('"');
        }
        sb.append("]".repeat(openBrackets));
        sb.append("}".repeat(openBraces));
        return sb.toString();
    }

    private static String mapAiError(Exception e) {
        String detail = errorDetail(e);
        if (detail.contains("401") || detail.toLowerCase().contains("api key")
                || detail.toLowerCase().contains("incorrect api key")) {
            return jsonError("Clé API invalide. Vérifiez votre clé dans application.yml.");
        }
        if (detail.contains("text/plain")) {
            return jsonError("Réponse API non-JSON : vérifiez la clé et le modèle configurés dans application.yml.");
        }
        if (isTemporaryRateLimit(detail)) {
            int seconds = (int) (retryAfterMs(detail) / 1000);
            return jsonError(
                    "Limite de débit OpenRouter (modèle gratuit saturé). Attendez "
                            + seconds + " s puis réessayez. Limite gratuite : ~20 req/min, 200 req/jour.");
        }
        if (isQuotaExhausted(detail)) {
            return jsonError(
                    "Quota API épuisé. Vérifiez votre solde sur https://openrouter.ai/credits ou attendez la réinitialisation.");
        }
        if (detail.contains("404") && detail.toLowerCase().contains("no endpoints found")) {
            return jsonError(
                    "Modèle IA introuvable sur OpenRouter. Utilisez openrouter/free dans application.yml.");
        }
        return jsonError("Erreur IA : " + detail.substring(0, Math.min(detail.length(), 200)));
    }

    private static String errorDetail(Exception e) {
        return e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
    }

    /** 429 temporaire côté fournisseur gratuit OpenRouter (≠ quota compte épuisé). */
    private static boolean isTemporaryRateLimit(String detail) {
        if (!detail.contains("429")) {
            return false;
        }
        String lower = detail.toLowerCase();
        return lower.contains("rate-limit") || lower.contains("rate limited") || lower.contains("retry shortly");
    }

    private static boolean isQuotaExhausted(String detail) {
        String lower = detail.toLowerCase();
        return lower.contains("insufficient_quota") || lower.contains("resource_exhausted")
                || (detail.contains("429") && lower.contains("quota") && !isTemporaryRateLimit(detail));
    }

    private static long retryAfterMs(String detail) {
        Matcher matcher = RETRY_AFTER_SECONDS.matcher(detail);
        if (matcher.find()) {
            return (Long.parseLong(matcher.group(1)) + 2) * 1000L;
        }
        return 30_000L;
    }

    private static String jsonError(String message) {
        try {
            return JSON.writeValueAsString(Map.of("error", message));
        } catch (JsonProcessingException e) {
            return "{\"error\":\"Erreur inconnue\"}";
        }
    }
}
