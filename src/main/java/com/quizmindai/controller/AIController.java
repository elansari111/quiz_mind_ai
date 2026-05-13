package com.quizmindai.controller;

import com.quizmindai.ai.AIService;
import com.quizmindai.service.PdfService;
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
@CrossOrigin(origins = "*", maxAge = 3600)
public class AIController {

    private final AIService aiService;
    private final PdfService pdfService;

    public AIController(AIService aiService, PdfService pdfService) {
        this.aiService = aiService;
        this.pdfService = pdfService;
    }

    /**
     * Génère des questions depuis un texte fourni directement.
     * Body: { "text": "...", "nbQuestions": 5, "type": "QCM", "difficulty": "medium" }
     */
    @PostMapping("/generate/from-text")
    @PreAuthorize("hasRole('PROF')")
    public ResponseEntity<String> generateFromText(@RequestBody Map<String, Object> body) {
        String text = (String) body.getOrDefault("text", "");
        int nb = (int) body.getOrDefault("nbQuestions", 5);
        String type = (String) body.getOrDefault("type", "QCM");
        String difficulty = (String) body.getOrDefault("difficulty", "medium");

        if (text.isBlank()) {
            return ResponseEntity.badRequest().body("{\"error\": \"Le texte est requis\"}");
        }

        String result = switch (type.toUpperCase()) {
            case "TRUE_FALSE", "VRAI_FAUX" -> aiService.generateTrueFalseFromText(text, nb);
            case "OPEN", "OUVERT"           -> aiService.generateOpenQuestionsFromText(text, nb);
            default                          -> aiService.generateQCMFromText(text, nb, difficulty);
        };

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(result);
    }

    /**
     * Génère des questions depuis un fichier PDF uploadé.
     * Multipart: file (PDF), nbQuestions, type, difficulty
     */
    @PostMapping(value = "/generate/from-pdf", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("hasRole('PROF')")
    public ResponseEntity<String> generateFromPdf(
            @RequestParam("file") MultipartFile file,
            @RequestParam(defaultValue = "5") int nbQuestions,
            @RequestParam(defaultValue = "QCM") String type,
            @RequestParam(defaultValue = "medium") String difficulty) {

        try {
            String text = pdfService.extractTextFromPdf(file);
            if (text.isBlank()) {
                return ResponseEntity.badRequest().body("{\"error\": \"Impossible d'extraire le texte du PDF\"}");
            }

            String result = switch (type.toUpperCase()) {
                case "TRUE_FALSE" -> aiService.generateTrueFalseFromText(text, nbQuestions);
                case "OPEN"       -> aiService.generateOpenQuestionsFromText(text, nbQuestions);
                default           -> aiService.generateQCMFromText(text, nbQuestions, difficulty);
            };

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(result);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("{\"error\": \"" + e.getMessage() + "\"}");
        } catch (IOException e) {
            return ResponseEntity.internalServerError()
                    .body("{\"error\": \"Erreur lors du traitement du PDF\"}");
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
}
