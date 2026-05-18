package com.quizmindai.dto;

import com.fasterxml.jackson.annotation.JsonAlias;

public class AiGeneratedAnswerDto {

    @JsonAlias("answerText")
    private String text;

    private Boolean isCorrect;

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public Boolean getIsCorrect() {
        return isCorrect;
    }

    public void setIsCorrect(Boolean isCorrect) {
        this.isCorrect = isCorrect;
    }
}
