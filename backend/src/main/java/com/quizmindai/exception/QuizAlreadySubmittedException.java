package com.quizmindai.exception;

public class QuizAlreadySubmittedException extends QuizMindAiException {
    
    public QuizAlreadySubmittedException(Long submissionId) {
        super(String.format("Quiz with submission id %d has already been submitted", submissionId));
    }
}
