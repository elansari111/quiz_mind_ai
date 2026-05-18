package com.quizmindai.controller;

import com.quizmindai.dto.SubmissionDto;
import com.quizmindai.dto.StudentAnswerDto;
import com.quizmindai.entity.Submission;
import com.quizmindai.entity.User;
import com.quizmindai.service.SubmissionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller pour les soumissions (quiz & examens).
 *
 * POST /api/submissions/start/{quizId}   → démarrer un quiz
 * POST /api/submissions/{id}/answer      → soumettre une réponse
 * POST /api/submissions/{id}/submit      → finaliser
 * GET  /api/submissions/my              → historique de l'étudiant connecté
 * GET  /api/submissions/quiz/{quizId}   → résultats d'un quiz (PROF)
 */
@RestController
@RequestMapping("/api/submissions")
public class SubmissionController {

    private final SubmissionService submissionService;

    public SubmissionController(SubmissionService submissionService) {
        this.submissionService = submissionService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ETUDIANT') or hasRole('PROF')")
    public ResponseEntity<SubmissionDto> submitFullQuiz(
            @Valid @RequestBody com.quizmindai.dto.SubmissionRequest request,
            @AuthenticationPrincipal UserDetails currentUser) {
        Long userId = ((User) currentUser).getId();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(submissionService.submitFullQuiz(request, userId));
    }

    @PostMapping("/start/{quizId}")
    @PreAuthorize("hasRole('ETUDIANT') or hasRole('PROF')")
    public ResponseEntity<SubmissionDto> startQuiz(
            @PathVariable Long quizId,
            @AuthenticationPrincipal UserDetails currentUser) {
        Long userId = ((User) currentUser).getId();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(submissionService.startQuiz(quizId, userId));
    }

    @PostMapping("/exam/{examId}/start")
    @PreAuthorize("hasRole('ETUDIANT')")
    public ResponseEntity<SubmissionDto> startExam(
            @PathVariable Long examId,
            @AuthenticationPrincipal UserDetails currentUser) {
        Long userId = ((User) currentUser).getId();
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(submissionService.startExam(examId, userId));
    }

    @GetMapping("/exam/{examId}/active")
    @PreAuthorize("hasRole('ETUDIANT')")
    public ResponseEntity<SubmissionDto> getActiveExamSubmission(
            @PathVariable Long examId,
            @AuthenticationPrincipal UserDetails currentUser) {
        Long userId = ((User) currentUser).getId();
        return submissionService.getActiveExamSubmission(examId, userId)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.noContent().build());
    }

    @PostMapping("/{submissionId}/progress")
    @PreAuthorize("hasRole('ETUDIANT')")
    public ResponseEntity<Void> reportProgress(
            @PathVariable Long submissionId,
            @RequestBody java.util.Map<String, Integer> body,
            @AuthenticationPrincipal UserDetails currentUser) {
        Long userId = ((User) currentUser).getId();
        submissionService.reportExamProgress(
                submissionId,
                userId,
                body.getOrDefault("answeredCount", 0),
                body.getOrDefault("totalQuestions", 0));
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{submissionId}/answer")
    @PreAuthorize("hasRole('ETUDIANT') or hasRole('PROF')")
    public ResponseEntity<SubmissionDto> submitAnswer(
            @PathVariable Long submissionId,
            @Valid @RequestBody StudentAnswerDto answerDto) {
        return ResponseEntity.ok(submissionService.submitAnswer(submissionId, answerDto));
    }

    @PostMapping("/{submissionId}/submit")
    @PreAuthorize("hasRole('ETUDIANT') or hasRole('PROF')")
    public ResponseEntity<SubmissionDto> submitQuiz(@PathVariable Long submissionId) {
        return ResponseEntity.ok(submissionService.submitQuiz(submissionId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SubmissionDto> getById(@PathVariable Long id) {
        return submissionService.getSubmissionById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /** Alias /my pour le frontend React */
    @GetMapping("/my")
    @PreAuthorize("hasRole('ETUDIANT') or hasRole('PROF')")
    public ResponseEntity<List<SubmissionDto>> getMySubmissions(
            @AuthenticationPrincipal UserDetails currentUser) {
        Long userId = ((User) currentUser).getId();
        return ResponseEntity.ok(submissionService.getSubmissionsByStudent(userId));
    }

    @GetMapping("/quiz/{quizId}")
    @PreAuthorize("hasRole('PROF')")
    public ResponseEntity<List<SubmissionDto>> getByQuiz(@PathVariable Long quizId) {
        return ResponseEntity.ok(submissionService.getSubmissionsByQuiz(quizId));
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("hasRole('PROF')")
    public ResponseEntity<List<SubmissionDto>> getByStatus(@PathVariable String status) {
        Submission.SubmissionStatus s = Submission.SubmissionStatus.valueOf(status.toUpperCase());
        return ResponseEntity.ok(submissionService.getSubmissionsByStatus(s));
    }

    @PutMapping("/{id}/grade")
    @PreAuthorize("hasRole('PROF')")
    public ResponseEntity<SubmissionDto> grade(@PathVariable Long id) {
        return ResponseEntity.ok(submissionService.gradeSubmission(id));
    }
}
