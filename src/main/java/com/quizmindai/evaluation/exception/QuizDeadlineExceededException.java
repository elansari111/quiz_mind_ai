package com.quizmindai.evaluation.exception;

public class QuizDeadlineExceededException extends RuntimeException {

    public QuizDeadlineExceededException(String message) {
        super(message);
    }
}
