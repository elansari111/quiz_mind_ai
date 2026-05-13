package com.quizmindai.dto;

import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public class StudentAnswerDto {

    private Long id;

    @Size(max = 1000, message = "Text answer must not exceed 1000 characters")
    private String textAnswer;

    private Integer score;

    private Boolean isCorrect;

    private LocalDateTime answeredAt;

    private Long submissionId;

    private Long questionId;

    private String questionText;

    private Long selectedAnswerId;

    private String selectedAnswerText;

    public StudentAnswerDto() {}

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private StudentAnswerDto instance = new StudentAnswerDto();

        public Builder id(Long id) { instance.id = id; return this; }
        public Builder textAnswer(String textAnswer) { instance.textAnswer = textAnswer; return this; }
        public Builder score(Integer score) { instance.score = score; return this; }
        public Builder isCorrect(Boolean isCorrect) { instance.isCorrect = isCorrect; return this; }
        public Builder answeredAt(LocalDateTime answeredAt) { instance.answeredAt = answeredAt; return this; }
        public Builder submissionId(Long submissionId) { instance.submissionId = submissionId; return this; }
        public Builder questionId(Long questionId) { instance.questionId = questionId; return this; }
        public Builder questionText(String questionText) { instance.questionText = questionText; return this; }
        public Builder selectedAnswerId(Long selectedAnswerId) { instance.selectedAnswerId = selectedAnswerId; return this; }
        public Builder selectedAnswerText(String selectedAnswerText) { instance.selectedAnswerText = selectedAnswerText; return this; }

        public StudentAnswerDto build() { return instance; }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTextAnswer() { return textAnswer; }
    public void setTextAnswer(String textAnswer) { this.textAnswer = textAnswer; }
    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }
    public Boolean getIsCorrect() { return isCorrect; }
    public void setIsCorrect(Boolean isCorrect) { this.isCorrect = isCorrect; }
    public LocalDateTime getAnsweredAt() { return answeredAt; }
    public void setAnsweredAt(LocalDateTime answeredAt) { this.answeredAt = answeredAt; }
    public Long getSubmissionId() { return submissionId; }
    public void setSubmissionId(Long submissionId) { this.submissionId = submissionId; }
    public Long getQuestionId() { return questionId; }
    public void setQuestionId(Long questionId) { this.questionId = questionId; }
    public String getQuestionText() { return questionText; }
    public void setQuestionText(String questionText) { this.questionText = questionText; }
    public Long getSelectedAnswerId() { return selectedAnswerId; }
    public void setSelectedAnswerId(Long selectedAnswerId) { this.selectedAnswerId = selectedAnswerId; }
    public String getSelectedAnswerText() { return selectedAnswerText; }
    public void setSelectedAnswerText(String selectedAnswerText) { this.selectedAnswerText = selectedAnswerText; }
}
