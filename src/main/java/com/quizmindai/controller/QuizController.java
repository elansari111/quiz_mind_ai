package com.quizmindai.controller;

import com.quizmindai.dto.ImportAiQuestionsRequest;
import com.quizmindai.dto.QuizDto;
import com.quizmindai.entity.User;
import com.quizmindai.service.QuizService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller pour la gestion des quiz.
 *
 * GET  /api/quizzes           → tous les quiz actifs
 * GET  /api/quizzes/my        → quiz du prof connecté
 * GET  /api/quizzes/{id}      → détail d'un quiz
 * POST /api/quizzes           → créer (PROF)
 * PUT  /api/quizzes/{id}      → modifier (PROF)
 * DELETE /api/quizzes/{id}    → supprimer (PROF)
 */
@RestController
@RequestMapping("/api/quizzes")
public class QuizController {

    private final QuizService quizService;

    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    @PostMapping
    @PreAuthorize("hasRole('PROF')")
    public ResponseEntity<QuizDto> createQuiz(
            @Valid @RequestBody QuizDto quizDto,
            @AuthenticationPrincipal UserDetails currentUser) {
        // Récupérer l'ID depuis le contexte de sécurité
        Long userId = ((User) currentUser).getId();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(quizService.createQuiz(quizDto, userId));
    }

    @GetMapping
    public ResponseEntity<List<QuizDto>> getAllQuizzes() {
        return ResponseEntity.ok(quizService.getActiveQuizzes());
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('PROF')")
    public ResponseEntity<List<QuizDto>> getAllQuizzesAdmin() {
        return ResponseEntity.ok(quizService.getAllQuizzes());
    }

    @GetMapping("/{id}")
    public ResponseEntity<QuizDto> getQuizById(@PathVariable Long id) {
        return quizService.getQuizById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /** Alias /my pour le frontend React */
    @GetMapping("/my")
    @PreAuthorize("hasRole('PROF')")
    public ResponseEntity<List<QuizDto>> getMyQuizzes(
            @AuthenticationPrincipal UserDetails currentUser) {
        Long userId = ((User) currentUser).getId();
        return ResponseEntity.ok(quizService.getQuizzesByCreatedBy(userId));
    }

    @GetMapping("/search")
    public ResponseEntity<List<QuizDto>> searchQuizzes(@RequestParam String title) {
        return ResponseEntity.ok(quizService.searchQuizzesByTitle(title));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('PROF')")
    public ResponseEntity<QuizDto> updateQuiz(
            @PathVariable Long id,
            @Valid @RequestBody QuizDto quizDto) {
        return ResponseEntity.ok(quizService.updateQuiz(id, quizDto));
    }

    @PutMapping("/{id}/activate")
    @PreAuthorize("hasRole('PROF')")
    public ResponseEntity<QuizDto> activateQuiz(@PathVariable Long id) {
        return ResponseEntity.ok(quizService.activateQuiz(id));
    }

    @PutMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('PROF')")
    public ResponseEntity<QuizDto> deactivateQuiz(@PathVariable Long id) {
        return ResponseEntity.ok(quizService.deactivateQuiz(id));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('PROF')")
    public ResponseEntity<Void> deleteQuiz(@PathVariable Long id) {
        quizService.deleteQuiz(id);
        return ResponseEntity.noContent().build();
    }

    /** Importe les questions générées par l'IA dans un quiz existant. */
    @PostMapping("/{id}/questions/import")
    @PreAuthorize("hasRole('PROF')")
    public ResponseEntity<QuizDto> importAiQuestions(
            @PathVariable Long id,
            @Valid @RequestBody ImportAiQuestionsRequest request,
            @AuthenticationPrincipal UserDetails currentUser) {
        Long userId = ((User) currentUser).getId();
        return ResponseEntity.ok(quizService.importAiQuestions(id, request, userId));
    }
}
