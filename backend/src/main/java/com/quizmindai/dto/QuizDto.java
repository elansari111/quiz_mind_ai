package com.quizmindai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;

public class QuizDto {

    private Long id;

    @NotBlank(message = "Title is required")
    @Size(max = 200, message = "Title must not exceed 200 characters")
    private String title;

    @Size(max = 1000, message = "Description must not exceed 1000 characters")
    private String description;

    @NotNull(message = "Duration is required")
    private Integer durationMinutes;

    private Boolean isActive;

    private Long createdById;

    private String createdByFirstName;

    private String createdByLastName;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private List<QuestionDto> questions;

    private Integer totalQuestions;

    private Integer maxScore;

    public QuizDto() {}

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private QuizDto instance = new QuizDto();
        public Builder id(Long id) { instance.id = id; return this; }
        public Builder title(String title) { instance.title = title; return this; }
        public Builder description(String description) { instance.description = description; return this; }
        public Builder durationMinutes(Integer durationMinutes) { instance.durationMinutes = durationMinutes; return this; }
        public Builder isActive(Boolean isActive) { instance.isActive = isActive; return this; }
        public Builder createdById(Long createdById) { instance.createdById = createdById; return this; }
        public Builder createdByFirstName(String createdByFirstName) { instance.createdByFirstName = createdByFirstName; return this; }
        public Builder createdByLastName(String createdByLastName) { instance.createdByLastName = createdByLastName; return this; }
        public Builder createdAt(LocalDateTime createdAt) { instance.createdAt = createdAt; return this; }
        public Builder updatedAt(LocalDateTime updatedAt) { instance.updatedAt = updatedAt; return this; }
        public Builder questions(List<QuestionDto> questions) { instance.questions = questions; return this; }
        public Builder totalQuestions(Integer totalQuestions) { instance.totalQuestions = totalQuestions; return this; }
        public Builder maxScore(Integer maxScore) { instance.maxScore = maxScore; return this; }
        public QuizDto build() { return instance; }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Integer getDurationMinutes() { return durationMinutes; }
    public void setDurationMinutes(Integer durationMinutes) { this.durationMinutes = durationMinutes; }
    public Boolean getIsActive() { return isActive; }
    public void setIsActive(Boolean isActive) { this.isActive = isActive; }
    public Long getCreatedById() { return createdById; }
    public void setCreatedById(Long createdById) { this.createdById = createdById; }
    public String getCreatedByFirstName() { return createdByFirstName; }
    public void setCreatedByFirstName(String createdByFirstName) { this.createdByFirstName = createdByFirstName; }
    public String getCreatedByLastName() { return createdByLastName; }
    public void setCreatedByLastName(String createdByLastName) { this.createdByLastName = createdByLastName; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public List<QuestionDto> getQuestions() { return questions; }
    public void setQuestions(List<QuestionDto> questions) { this.questions = questions; }
    public Integer getTotalQuestions() { return totalQuestions; }
    public void setTotalQuestions(Integer totalQuestions) { this.totalQuestions = totalQuestions; }
    public Integer getMaxScore() { return maxScore; }
    public void setMaxScore(Integer maxScore) { this.maxScore = maxScore; }
}
