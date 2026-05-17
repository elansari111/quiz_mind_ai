package com.quizmindai.evaluation.controller;

import com.quizmindai.evaluation.dto.StudentQuizzesResponseDTO;
import com.quizmindai.evaluation.dto.SubmitTentativeResultDTO;
import com.quizmindai.evaluation.dto.TentativeQuestionsDTO;
import com.quizmindai.evaluation.service.StudentQuizzesService;
import com.quizmindai.evaluation.support.EvalUserResolver;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/student")
@PreAuthorize("hasRole('ETUDIANT')")
public class StudentQuizzesController {

    private final StudentQuizzesService studentQuizzesService;
    private final EvalUserResolver evalUserResolver;

    public StudentQuizzesController(StudentQuizzesService studentQuizzesService,
                                    EvalUserResolver evalUserResolver) {
        this.studentQuizzesService = studentQuizzesService;
        this.evalUserResolver = evalUserResolver;
    }

    @GetMapping("/quizzes")
    public ResponseEntity<StudentQuizzesResponseDTO> getAvailableQuizzes(
            @AuthenticationPrincipal UserDetails currentUser) {
        Long studentId = evalUserResolver.resolveStudentId(currentUser);
        return ResponseEntity.ok(studentQuizzesService.getAvailableQuizzes(studentId));
    }

    @GetMapping("/tentative/{tentativeId}/questions")
    public ResponseEntity<TentativeQuestionsDTO> getQuestions(
            @PathVariable Long tentativeId,
            @AuthenticationPrincipal UserDetails currentUser) {
        Long studentId = evalUserResolver.resolveStudentId(currentUser);
        return ResponseEntity.ok(studentQuizzesService.getTentativeQuestions(tentativeId, studentId));
    }

    @GetMapping("/tentative/{tentativeId}/result")
    public ResponseEntity<SubmitTentativeResultDTO> getResult(
            @PathVariable Long tentativeId,
            @AuthenticationPrincipal UserDetails currentUser) {
        Long studentId = evalUserResolver.resolveStudentId(currentUser);
        return ResponseEntity.ok(studentQuizzesService.getTentativeResult(tentativeId, studentId));
    }
}
