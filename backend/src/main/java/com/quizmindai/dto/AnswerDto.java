package com.quizmindai.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class AnswerDto {

    private Long id;

    @NotBlank(message = "Answer text is required")
    @Size(max = 500, message = "Answer text must not exceed 500 characters")
    private String answerText;

    private Boolean isCorrect;

    private Integer orderIndex;

    private Long questionId;

    public AnswerDto() {}

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private AnswerDto instance = new AnswerDto();
        public Builder id(Long id) { instance.id = id; return this; }
        public Builder answerText(String answerText) { instance.answerText = answerText; return this; }
        public Builder isCorrect(Boolean isCorrect) { instance.isCorrect = isCorrect; return this; }
        public Builder orderIndex(Integer orderIndex) { instance.orderIndex = orderIndex; return this; }
        public Builder questionId(Long questionId) { instance.questionId = questionId; return this; }
        public AnswerDto build() { return instance; }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getAnswerText() { return answerText; }
    public void setAnswerText(String answerText) { this.answerText = answerText; }

    /** Alias pour le frontend (format IA / ExamPage). */
    @JsonProperty("text")
    public String getText() { return answerText; }
    public Boolean getIsCorrect() { return isCorrect; }
    public void setIsCorrect(Boolean isCorrect) { this.isCorrect = isCorrect; }
    public Integer getOrderIndex() { return orderIndex; }
    public void setOrderIndex(Integer orderIndex) { this.orderIndex = orderIndex; }
    public Long getQuestionId() { return questionId; }
    public void setQuestionId(Long questionId) { this.questionId = questionId; }
}
