package com.quizmindai.ai;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.List;
import java.util.Map;

/**
 * Appels directs à l'API OpenRouter (format OpenAI).
 * Contourne les réponses vides de Spring AI avec certains modèles gratuits (reasoning, etc.).
 */
@Component
public class OpenRouterClient {

    private static final Logger log = LoggerFactory.getLogger(OpenRouterClient.class);

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final String model;
    private final int maxTokens;

    public OpenRouterClient(
            @Value("${spring.ai.openai.api-key:}") String apiKey,
            @Value("${spring.ai.openai.base-url:https://api.groq.com/openai/v1}") String baseUrl,
            @Value("${spring.ai.openai.chat.options.model:openrouter/free}") String model,
            @Value("${spring.ai.openai.chat.options.max-tokens:2000}") int maxTokens,
            ObjectMapper objectMapper) {
        this.model = model;
        this.maxTokens = maxTokens;
        this.objectMapper = objectMapper;
        log.info("[OpenRouterClient] Base URL: {} | Key prefix: {}", baseUrl,
                apiKey.length() > 8 ? apiKey.substring(0, 8) + "..." : "(empty)");
        this.restClient = RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader("Authorization", "Bearer " + apiKey)
                .defaultHeader("HTTP-Referer", "http://localhost:8081")
                .defaultHeader("X-Title", "Quiz Mind AI")
                .build();
    }

    public String chat(String userPrompt) {
        Map<String, Object> request = Map.of(
                "model", model,
                "max_tokens", maxTokens,
                "temperature", 0.7,
                "messages", List.of(Map.of("role", "user", "content", userPrompt))
        );

        try {
            String responseBody = restClient.post()
                    .uri("/chat/completions")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(request)
                    .retrieve()
                    .body(String.class);

            return extractAssistantText(responseBody);
        } catch (RestClientResponseException e) {
            String body = e.getResponseBodyAsString();
            log.error("OpenRouter HTTP {}: {}", e.getStatusCode().value(), body);
            throw new OpenRouterException(e.getStatusCode().value(), body != null ? body : e.getMessage());
        }
    }

    private String extractAssistantText(String responseBody) throws OpenRouterException {
        if (responseBody == null || responseBody.isBlank()) {
            throw new OpenRouterException(502, "Réponse OpenRouter vide");
        }

        try {
            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode error = root.path("error");
            if (!error.isMissingNode() && !error.isNull()) {
                String msg = error.path("message").asText(error.toString());
                int code = error.path("code").asInt(502);
                throw new OpenRouterException(code, msg);
            }

            JsonNode message = root.path("choices").path(0).path("message");
            String content = textOrEmpty(message.path("content"));
            if (!content.isBlank()) {
                return content.trim();
            }

            // Modèles « thinking » : parfois seul le champ reasoning est rempli
            String reasoning = textOrEmpty(message.path("reasoning"));
            if (!reasoning.isBlank()) {
                log.debug("Contenu principal vide, utilisation du champ reasoning");
                return reasoning.trim();
            }

            String modelUsed = root.path("model").asText("?");
            throw new OpenRouterException(502,
                    "Réponse vide du modèle " + modelUsed + ". Réessayez dans quelques secondes.");
        } catch (OpenRouterException e) {
            throw e;
        } catch (Exception e) {
            throw new OpenRouterException(502, "Impossible de lire la réponse OpenRouter : " + e.getMessage());
        }
    }

    private static String textOrEmpty(JsonNode node) {
        return node.isMissingNode() || node.isNull() ? "" : node.asText("");
    }

    static class OpenRouterException extends RuntimeException {
        private final int statusCode;

        OpenRouterException(int statusCode, String message) {
            super(message);
            this.statusCode = statusCode;
        }

        int getStatusCode() {
            return statusCode;
        }
    }
}
