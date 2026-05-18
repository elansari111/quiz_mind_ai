package com.quizmindai.evaluation.controller;

import com.quizmindai.evaluation.dto.QuizDTO;
import com.quizmindai.evaluation.dto.QuizLeaderboardEntryDTO;
import com.quizmindai.evaluation.dto.QuizStatisticsDTO;
import com.quizmindai.evaluation.service.EvaluationQuizService;
import com.quizmindai.evaluation.dto.TeacherQuizBoardDTO;
import com.quizmindai.evaluation.dto.TentativeAttemptDTO;
import com.quizmindai.evaluation.dto.TentativeDetailDTO;
import com.quizmindai.evaluation.dto.TeacherQuizSummaryDTO;
import com.quizmindai.evaluation.service.TeacherDashboardService;
import com.quizmindai.evaluation.support.EvalUserResolver;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/teacher")
@PreAuthorize("hasRole('PROF')")
public class TeacherDashboardController {

    private final TeacherDashboardService teacherDashboardService;
    private final EvaluationQuizService evaluationQuizService;
    private final EvalUserResolver evalUserResolver;

    public TeacherDashboardController(TeacherDashboardService teacherDashboardService,
                                      EvaluationQuizService evaluationQuizService,
                                      EvalUserResolver evalUserResolver) {
        this.teacherDashboardService = teacherDashboardService;
        this.evaluationQuizService = evaluationQuizService;
        this.evalUserResolver = evalUserResolver;
    }

    @PostMapping("/quizzes")
    public ResponseEntity<QuizDTO> createEvalQuiz(
            @Valid @RequestBody QuizDTO quizDto,
            @AuthenticationPrincipal UserDetails currentUser) {
        Long profId = evalUserResolver.resolveProfId(currentUser);
        quizDto.setProfesseurId(profId);
        return ResponseEntity.status(HttpStatus.CREATED).body(evaluationQuizService.createQuiz(quizDto));
    }

    @GetMapping("/quizzes")
    public ResponseEntity<List<TeacherQuizSummaryDTO>> getQuizzes(
            @AuthenticationPrincipal UserDetails currentUser) {
        Long profId = evalUserResolver.resolveProfId(currentUser);
        return ResponseEntity.ok(teacherDashboardService.getQuizzesForProf(profId));
    }

    @GetMapping("/quizzes/board")
    public ResponseEntity<TeacherQuizBoardDTO> getQuizBoard(
            @AuthenticationPrincipal UserDetails currentUser) {
        Long profId = evalUserResolver.resolveProfId(currentUser);
        return ResponseEntity.ok(teacherDashboardService.getQuizBoard(profId));
    }

    @GetMapping("/quiz/{quizId}/attempts")
    public ResponseEntity<List<TentativeAttemptDTO>> getQuizAttempts(
            @PathVariable Long quizId,
            @AuthenticationPrincipal UserDetails currentUser) {
        Long profId = evalUserResolver.resolveProfId(currentUser);
        return ResponseEntity.ok(teacherDashboardService.getAttemptsForQuiz(profId, quizId));
    }

    @GetMapping("/tentative/{tentativeId}/detail")
    public ResponseEntity<TentativeDetailDTO> getTentativeDetail(
            @PathVariable Long tentativeId,
            @AuthenticationPrincipal UserDetails currentUser) {
        Long profId = evalUserResolver.resolveProfId(currentUser);
        return ResponseEntity.ok(teacherDashboardService.getTentativeDetail(profId, tentativeId));
    }

    @GetMapping("/quiz/{quizId}/leaderboard")
    public ResponseEntity<List<QuizLeaderboardEntryDTO>> getLeaderboard(
            @PathVariable Long quizId,
            @AuthenticationPrincipal UserDetails currentUser) {
        Long profId = evalUserResolver.resolveProfId(currentUser);
        return ResponseEntity.ok(teacherDashboardService.getLeaderboard(profId, quizId));
    }

    @GetMapping("/quiz/{quizId}/statistics")
    public ResponseEntity<QuizStatisticsDTO> getStatistics(
            @PathVariable Long quizId,
            @AuthenticationPrincipal UserDetails currentUser) {
        Long profId = evalUserResolver.resolveProfId(currentUser);
        return ResponseEntity.ok(teacherDashboardService.getStatistics(profId, quizId));
    }
}
