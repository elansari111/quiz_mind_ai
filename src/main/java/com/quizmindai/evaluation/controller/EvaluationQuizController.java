package com.quizmindai.evaluation.controller;

import com.quizmindai.evaluation.dto.QuizDTO;
import com.quizmindai.evaluation.dto.QuizEtudiantDTO;
import com.quizmindai.evaluation.dto.ReponseDTO;
import com.quizmindai.evaluation.dto.TentativeQuizDTO;
import com.quizmindai.evaluation.service.EvaluationQuizService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * API REST du module d'évaluation (tables eval_*).
 * Préfixe distinct de {@code /api/quizzes} pour ne pas interférer avec l'existant.
 */
@RestController
@RequestMapping("/api/eval")
public class EvaluationQuizController {

    private final EvaluationQuizService quizService;

    public EvaluationQuizController(EvaluationQuizService quizService) {
        this.quizService = quizService;
    }

    @PostMapping("/quizzes")
    public ResponseEntity<QuizDTO> createQuiz(@Valid @RequestBody QuizDTO quizDto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(quizService.createQuiz(quizDto));
    }

    @GetMapping("/quizzes/students/{studentId}")
    public ResponseEntity<List<QuizDTO>> getAllQuizzesForStudents(@PathVariable Long studentId) {
        return ResponseEntity.ok(quizService.getAllQuizzesForStudents(studentId));
    }

    @GetMapping("/quizzes/{quizId}/students/{studentId}")
    public ResponseEntity<QuizEtudiantDTO> getQuizForStudent(
            @PathVariable Long quizId,
            @PathVariable Long studentId) {
        return ResponseEntity.ok(quizService.getQuizForStudent(quizId, studentId));
    }

    @PostMapping("/tentatives/{tentativeId}/submit")
    public ResponseEntity<TentativeQuizDTO> submitQuiz(
            @PathVariable Long tentativeId,
            @RequestBody List<ReponseDTO> reponses) {
        return ResponseEntity.ok(quizService.submitQuiz(tentativeId, reponses));
    }
}
