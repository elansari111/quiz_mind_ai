package com.quizmindai.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.ArrayList;
import java.util.List;

public class ImportAiQuestionsRequest {

    @NotEmpty(message = "Au moins une question est requise")
    @Valid
    private List<AiGeneratedQuestionDto> questions = new ArrayList<>();

    public List<AiGeneratedQuestionDto> getQuestions() {
        return questions;
    }

    public void setQuestions(List<AiGeneratedQuestionDto> questions) {
        this.questions = questions != null ? questions : new ArrayList<>();
    }
}
