package com.quizmindai.evaluation.service;

import com.quizmindai.evaluation.dto.StudentQuizzesResponseDTO;
import com.quizmindai.evaluation.dto.TentativeQuestionsDTO;
import com.quizmindai.evaluation.dto.SubmitTentativeResultDTO;

public interface StudentQuizzesService {

    StudentQuizzesResponseDTO getAvailableQuizzes(Long studentId);

    TentativeQuestionsDTO getTentativeQuestions(Long tentativeId, Long studentId);

    SubmitTentativeResultDTO getTentativeResult(Long tentativeId, Long studentId);
}
