package com.quizmindai.controller;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.quizmindai.ai.AIService;
import com.quizmindai.service.PdfService;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;

/**
 * REST Controller pour les fonctionnalités IA.
 *
 * POST /api/ai/generate/from-text      → générer questions depuis texte
 * POST /api/ai/generate/from-pdf       → générer questions depuis PDF
 * POST /api/ai/evaluate                → évaluer une réponse ouverte
 * POST /api/ai/feedback                → feedback global de soumission
 * POST /api/ai/explain                 → explication d'une réponse
 */
@RestController
@RequestMapping("/api/ai")
public class AIController {

    private final AIService aiService;
    private final PdfService pdfService;
    private final ObjectMapper objectMapper;

    public AIController(AIService aiService, PdfService pdfService, ObjectMapper objectMapper) {
        this.aiService = aiService;
        this.pdfService = pdfService;
        this.objectMapper = objectMapper;
    }

    /**
     * Génère des questions depuis un texte fourni directement.
     * Body: { "text": "...", "nbQuestions": 5, "type": "QCM", "difficulty": "medium" }
     */
    @PostMapping("/generate/from-text")
    @PreAuthorize("hasRole('PROF')")
    public ResponseEntity<JsonNode> generateFromText(@RequestBody Map<String, Object> body) {
        try {
            String text = (String) body.getOrDefault("text", "");
            int nb = intFromBody(body, "nbQuestions", 5);
            String type = (String) body.getOrDefault("type", "QCM");
            String difficulty = (String) body.getOrDefault("difficulty", "medium");

            if (text.isBlank()) {
                return errorEntity(HttpStatus.BAD_REQUEST, "Le texte est requis");
            }

            String result = switch (type.toUpperCase()) {
                case "TRUE_FALSE", "VRAI_FAUX" -> aiService.generateTrueFalseFromText(text, nb);
                case "OPEN", "OUVERT"           -> aiService.generateOpenQuestionsFromText(text, nb);
                default                          -> aiService.generateQCMFromText(text, nb, difficulty);
            };

            return toJsonEntity(result);
        } catch (Exception e) {
            System.err.println("[AIController] Erreur lors de la génération depuis le texte : " + e.getMessage());
            e.printStackTrace();
            return errorEntity(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur lors du traitement du texte : " + e.getMessage());
        }
    }

    /**
     * Génère des questions depuis un fichier PDF uploadé.
     * Multipart: file (PDF), nbQuestions, type, difficulty
     */
    @PostMapping(value = "/generate/from-pdf", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('PROF')")
    public ResponseEntity<JsonNode> generateFromPdf(
            @RequestParam("file") MultipartFile file,
            @RequestParam(defaultValue = "5") int nbQuestions,
            @RequestParam(defaultValue = "QCM") String type,
            @RequestParam(defaultValue = "medium") String difficulty) {

        try {
            String text = pdfService.extractTextFromPdf(file);
            if (text.isBlank()) {
                return errorEntity(HttpStatus.BAD_REQUEST, "Impossible d'extraire le texte du PDF");
            }

            String result = switch (type.toUpperCase()) {
                case "TRUE_FALSE" -> aiService.generateTrueFalseFromText(text, nbQuestions);
                case "OPEN"       -> aiService.generateOpenQuestionsFromText(text, nbQuestions);
                default           -> aiService.generateQCMFromText(text, nbQuestions, difficulty);
            };

            return toJsonEntity(result);

        } catch (IllegalArgumentException e) {
            return errorEntity(HttpStatus.BAD_REQUEST, e.getMessage());
        } catch (Exception e) {
            System.err.println("[AIController] Erreur lors de la génération depuis le PDF : " + e.getMessage());
            e.printStackTrace();
            return errorEntity(HttpStatus.INTERNAL_SERVER_ERROR, "Erreur lors du traitement du PDF : " + e.getMessage());
        }
    }

    /**
     * Évalue une réponse ouverte d'étudiant.
     * Body: { "question": "...", "studentAnswer": "...", "expectedAnswer": "...", "maxPoints": 2 }
     */
    @PostMapping("/evaluate")
    public ResponseEntity<String> evaluateAnswer(@RequestBody Map<String, Object> body) {
        String question       = (String) body.getOrDefault("question", "");
        String studentAnswer  = (String) body.getOrDefault("studentAnswer", "");
        String expectedAnswer = (String) body.getOrDefault("expectedAnswer", "");
        int maxPoints         = (int) body.getOrDefault("maxPoints", 1);

        String result = aiService.evaluateOpenAnswer(question, studentAnswer, expectedAnswer, maxPoints);
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(result);
    }

    /**
     * Génère une explication pour une réponse correcte.
     * Body: { "question": "...", "correctAnswer": "..." }
     */
    @PostMapping("/explain")
    public ResponseEntity<String> explainAnswer(@RequestBody Map<String, Object> body) {
        String question      = (String) body.getOrDefault("question", "");
        String correctAnswer = (String) body.getOrDefault("correctAnswer", "");

        String explanation = aiService.explainAnswer(question, correctAnswer);
        return ResponseEntity.ok("{\"explanation\": \"" + explanation + "\"}");
    }

    private ResponseEntity<JsonNode> toJsonEntity(String jsonString) {
        try {
            return ResponseEntity.ok(objectMapper.readTree(jsonString));
        } catch (JsonProcessingException e) {
            return errorEntity(HttpStatus.INTERNAL_SERVER_ERROR, "Réponse IA illisible");
        }
    }

    private ResponseEntity<JsonNode> errorEntity(HttpStatus status, String message) {
        return ResponseEntity.status(status)
                .body(objectMapper.createObjectNode().put("error", message));
    }

    private static int intFromBody(Map<String, Object> body, String key, int defaultValue) {
        Object value = body.get(key);
        if (value == null) {
            return defaultValue;
        }
        if (value instanceof Number number) {
            return number.intValue();
        }
        if (value instanceof String string) {
            return Integer.parseInt(string);
        }
        return defaultValue;
    }
}
