package com.quizmindai.dto;

import jakarta.validation.constraints.NotBlank;

import java.util.ArrayList;
import java.util.List;

/** Format JSON renvoyé par l'IA (génération QCM / Vrai-Faux / ouvertes). */
public class AiGeneratedQuestionDto {

    @NotBlank
    private String questionText;

    private String type;

    private Integer points;

    private String explanation;

    private String expectedAnswer;

    private List<AiGeneratedAnswerDto> answers = new ArrayList<>();

    public String getQuestionText() {
        return questionText;
    }

    public void setQuestionText(String questionText) {
        this.questionText = questionText;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Integer getPoints() {
        return points;
    }

    public void setPoints(Integer points) {
        this.points = points;
    }

    public String getExplanation() {
        return explanation;
    }

    public void setExplanation(String explanation) {
        this.explanation = explanation;
    }

    public String getExpectedAnswer() {
        return expectedAnswer;
    }

    public void setExpectedAnswer(String expectedAnswer) {
        this.expectedAnswer = expectedAnswer;
    }

    public List<AiGeneratedAnswerDto> getAnswers() {
        return answers;
    }

    public void setAnswers(List<AiGeneratedAnswerDto> answers) {
        this.answers = answers != null ? answers : new ArrayList<>();
    }
}
