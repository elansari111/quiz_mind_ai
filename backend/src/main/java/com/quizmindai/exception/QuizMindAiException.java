package com.quizmindai.exception;

public class QuizMindAiException extends RuntimeException {
    
    public QuizMindAiException(String message) {
        super(message);
    }
    
    public QuizMindAiException(String message, Throwable cause) {
        super(message, cause);
    }
}
