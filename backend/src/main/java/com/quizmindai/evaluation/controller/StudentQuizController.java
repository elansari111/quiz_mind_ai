package com.quizmindai.evaluation.controller;

import com.quizmindai.evaluation.dto.StartQuizResponseDTO;
import com.quizmindai.evaluation.service.StudentQuizService;
import com.quizmindai.evaluation.support.EvalUserResolver;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/student/quiz")
@PreAuthorize("hasRole('ETUDIANT')")
public class StudentQuizController {

    private final StudentQuizService studentQuizService;
    private final EvalUserResolver evalUserResolver;

    public StudentQuizController(StudentQuizService studentQuizService,
                                 EvalUserResolver evalUserResolver) {
        this.studentQuizService = studentQuizService;
        this.evalUserResolver = evalUserResolver;
    }

    @PostMapping("/{quizId}/start")
    public ResponseEntity<StartQuizResponseDTO> startQuiz(
            @PathVariable Long quizId,
            @RequestHeader(value = "X-Quiz-Tab-Session", required = false) String tabSessionId,
            @AuthenticationPrincipal UserDetails currentUser) {

        Long studentId = evalUserResolver.resolveStudentId(currentUser);
        StartQuizResponseDTO response = studentQuizService.startQuiz(quizId, studentId, tabSessionId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
