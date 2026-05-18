package com.quizmindai.evaluation.service;

import com.quizmindai.evaluation.dto.QuizDTO;
import com.quizmindai.evaluation.dto.QuizEtudiantDTO;
import com.quizmindai.evaluation.dto.ReponseDTO;
import com.quizmindai.evaluation.dto.TentativeQuizDTO;

import java.util.List;

/**
 * Service métier du module d'évaluation (consigne TP).
 * Distinct de {@link com.quizmindai.service.QuizService} déjà utilisé par l'application.
 */
public interface EvaluationQuizService {

    QuizDTO createQuiz(QuizDTO quizDto);

    List<QuizDTO> getAllQuizzesForStudents(Long studentId);

    QuizEtudiantDTO getQuizForStudent(Long quizId, Long studentId);

    TentativeQuizDTO submitQuiz(Long tentativeId, List<ReponseDTO> reponses);
}
