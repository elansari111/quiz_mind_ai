package com.quizmindai.evaluation.controller;

import com.quizmindai.evaluation.dto.ReponseDTO;
import com.quizmindai.evaluation.dto.SubmitTentativeResultDTO;
import com.quizmindai.evaluation.dto.TentativeProgressDTO;
import com.quizmindai.evaluation.service.StudentTentativeService;
import com.quizmindai.evaluation.support.EvalUserResolver;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/student/tentative")
@PreAuthorize("hasRole('ETUDIANT')")
public class StudentTentativeController {

    private final StudentTentativeService studentTentativeService;
    private final EvalUserResolver evalUserResolver;

    public StudentTentativeController(StudentTentativeService studentTentativeService,
                                      EvalUserResolver evalUserResolver) {
        this.studentTentativeService = studentTentativeService;
        this.evalUserResolver = evalUserResolver;
    }

    @PostMapping("/{tentativeId}/progress")
    public ResponseEntity<Void> reportProgress(
            @PathVariable Long tentativeId,
            @RequestBody TentativeProgressDTO progress,
            @AuthenticationPrincipal UserDetails currentUser) {
        Long studentId = evalUserResolver.resolveStudentId(currentUser);
        studentTentativeService.reportProgress(tentativeId, studentId, progress);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{tentativeId}/submit")
    public ResponseEntity<SubmitTentativeResultDTO> submit(
            @PathVariable Long tentativeId,
            @RequestHeader(value = "X-Quiz-Tab-Session", required = false) String tabSessionId,
            @RequestBody List<ReponseDTO> reponses,
            @AuthenticationPrincipal UserDetails currentUser) {

        Long studentId = evalUserResolver.resolveStudentId(currentUser);
        return ResponseEntity.ok(
                studentTentativeService.submitTentative(tentativeId, studentId, tabSessionId, reponses));
    }
}
