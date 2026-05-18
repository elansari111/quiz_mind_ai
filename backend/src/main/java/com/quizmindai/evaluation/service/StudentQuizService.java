package com.quizmindai.evaluation.service;

import com.quizmindai.evaluation.dto.StartQuizResponseDTO;

public interface StudentQuizService {

    StartQuizResponseDTO startQuiz(Long quizId, Long studentId, String tabSessionId);
}
