package com.quizmindai.service;

import com.quizmindai.dto.ImportAiQuestionsRequest;
import com.quizmindai.dto.QuizDto;

import java.util.List;
import java.util.Optional;

public interface QuizService {
    
    QuizDto createQuiz(QuizDto quizDto, Long createdBy);
    
    Optional<QuizDto> getQuizById(Long id);
    
    List<QuizDto> getAllQuizzes();
    
    List<QuizDto> getQuizzesByCreatedBy(Long createdBy);
    
    List<QuizDto> getActiveQuizzes();
    
    QuizDto updateQuiz(Long id, QuizDto quizDto);
    
    void deleteQuiz(Long id);
    
    QuizDto activateQuiz(Long id);
    
    QuizDto deactivateQuiz(Long id);
    
    List<QuizDto> searchQuizzesByTitle(String title);

    QuizDto importAiQuestions(Long quizId, ImportAiQuestionsRequest request, Long ownerId);
}
