package com.quizmindai.controller;

import com.quizmindai.dto.ExamRequest;
import com.quizmindai.dto.ExamResponse;
import com.quizmindai.dto.ImportAiQuestionsRequest;
import com.quizmindai.dto.QuestionDto;
import com.quizmindai.entity.Exam.ExamStatus;
import com.quizmindai.dto.ExamAttemptDto;
import com.quizmindai.dto.ExamLeaderboardEntryDto;
import com.quizmindai.dto.ExamStatisticsDto;
import com.quizmindai.service.ExamMonitoringService;
import com.quizmindai.service.ExamService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller pour la gestion des examens.
 *
 * Endpoints :
 *   POST   /api/exams              → créer un examen (PROF)
 *   GET    /api/exams              → liste tous les examens
 *   GET    /api/exams/{id}         → détail d'un examen
 *   GET    /api/exams/my           → mes examens (PROF)
 *   PUT    /api/exams/{id}         → modifier (PROF, owner)
 *   DELETE /api/exams/{id}         → supprimer (PROF, owner)
 *   POST   /api/exams/{id}/start   → démarrer en temps réel (PROF)
 *   POST   /api/exams/{id}/finish  → terminer (PROF)
 */
@RestController
@RequestMapping("/api/exams")
public class ExamController {

    private final ExamService examService;
    private final ExamMonitoringService examMonitoringService;

    public ExamController(ExamService examService, ExamMonitoringService examMonitoringService) {
        this.examService = examService;
        this.examMonitoringService = examMonitoringService;
    }

    @PostMapping
    @PreAuthorize("hasRole('PROF')")
    public ResponseEntity<ExamResponse> createExam(
            @Valid @RequestBody ExamRequest request,
            @AuthenticationPrincipal UserDetails currentUser) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(examService.createExam(request, currentUser.getUsername()));
    }

    @GetMapping
    public ResponseEntity<List<ExamResponse>> getAllExams() {
        return ResponseEntity.ok(examService.getAllExams());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ExamResponse> getExamById(@PathVariable Long id) {
        return ResponseEntity.ok(examService.getExamById(id));
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('PROF')")
    public ResponseEntity<List<ExamResponse>> getMyExams(
            @AuthenticationPrincipal UserDetails currentUser) {
        return ResponseEntity.ok(examService.getExamsByProfessor(currentUser.getUsername()));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<ExamResponse>> getByStatus(@PathVariable ExamStatus status) {
        return ResponseEntity.ok(examService.getExamsByStatus(status));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('PROF')")
    public ResponseEntity<ExamResponse> updateExam(
            @PathVariable Long id,
            @Valid @RequestBody ExamRequest request,
            @AuthenticationPrincipal UserDetails currentUser) {
        return ResponseEntity.ok(examService.updateExam(id, request, currentUser.getUsername()));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('PROF')")
    public ResponseEntity<Void> deleteExam(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails currentUser) {
        examService.deleteExam(id, currentUser.getUsername());
        return ResponseEntity.noContent().build();
    }

    /** Ouvre la salle d'attente (lobby) pour l'examen */
    @PostMapping("/{id}/open-lobby")
    @PreAuthorize("hasRole('PROF')")
    public ResponseEntity<ExamResponse> openLobby(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails currentUser) {
        return ResponseEntity.ok(examService.openLobby(id, currentUser.getUsername()));
    }

    /** Lance l'examen (épreuve) en temps réel (notifie les étudiants via WebSocket) */
    @PostMapping("/{id}/start")
    @PreAuthorize("hasRole('PROF')")
    public ResponseEntity<ExamResponse> startExam(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails currentUser) {
        return ResponseEntity.ok(examService.startExam(id, currentUser.getUsername()));
    }

    /** Termine l'examen et force la soumission des copies en cours */
    @PostMapping("/{id}/finish")
    @PreAuthorize("hasRole('PROF')")
    public ResponseEntity<ExamResponse> finishExam(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails currentUser) {
        return ResponseEntity.ok(examService.finishExam(id, currentUser.getUsername()));
    }

    @GetMapping("/{id}/questions")
    public ResponseEntity<List<QuestionDto>> getExamQuestions(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails currentUser) {
        boolean reveal = currentUser.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_PROF"));
        return ResponseEntity.ok(examService.getExamQuestions(id, reveal));
    }

    @PostMapping("/{id}/questions/import")
    @PreAuthorize("hasRole('PROF')")
    public ResponseEntity<ExamResponse> importAiQuestions(
            @PathVariable Long id,
            @Valid @RequestBody ImportAiQuestionsRequest request,
            @AuthenticationPrincipal UserDetails currentUser) {
        return ResponseEntity.ok(examService.importAiQuestions(id, request, currentUser.getUsername()));
    }

    @PostMapping("/{id}/questions/import-quiz/{quizId}")
    @PreAuthorize("hasRole('PROF')")
    public ResponseEntity<ExamResponse> importQuestionsFromQuiz(
            @PathVariable Long id,
            @PathVariable Long quizId,
            @AuthenticationPrincipal UserDetails currentUser) {
        return ResponseEntity.ok(examService.importQuestionsFromQuiz(id, quizId, currentUser.getUsername()));
    }

    @GetMapping("/{id}/attempts")
    @PreAuthorize("hasRole('PROF')")
    public ResponseEntity<List<ExamAttemptDto>> getExamAttempts(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails currentUser) {
        return ResponseEntity.ok(examMonitoringService.getAttempts(id, currentUser.getUsername()));
    }

    @GetMapping("/{id}/statistics")
    @PreAuthorize("hasRole('PROF')")
    public ResponseEntity<ExamStatisticsDto> getExamStatistics(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails currentUser) {
        return ResponseEntity.ok(examMonitoringService.getStatistics(id, currentUser.getUsername()));
    }

    @GetMapping("/{id}/leaderboard")
    @PreAuthorize("hasRole('PROF')")
    public ResponseEntity<List<ExamLeaderboardEntryDto>> getExamLeaderboard(
            @PathVariable Long id,
            @AuthenticationPrincipal UserDetails currentUser) {
        return ResponseEntity.ok(examMonitoringService.getLeaderboard(id, currentUser.getUsername()));
    }
}
