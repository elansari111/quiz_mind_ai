package com.quizmindai.dto;

import com.quizmindai.entity.Question;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public class QuestionDto {

    private Long id;

    @NotBlank(message = "Question text is required")
    @Size(max = 1000, message = "Question text must not exceed 1000 characters")
    private String questionText;

    @NotNull(message = "Question type is required")
    private Question.QuestionType questionType;

    private Integer points;

    private Integer orderIndex;

    private Long quizId;

    private Long examId;

    private List<AnswerDto> answers;

    private Integer correctAnswerCount;

    public QuestionDto() {}

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private QuestionDto instance = new QuestionDto();
        public Builder id(Long id) { instance.id = id; return this; }
        public Builder questionText(String questionText) { instance.questionText = questionText; return this; }
        public Builder questionType(Question.QuestionType questionType) { instance.questionType = questionType; return this; }
        public Builder points(Integer points) { instance.points = points; return this; }
        public Builder orderIndex(Integer orderIndex) { instance.orderIndex = orderIndex; return this; }
        public Builder quizId(Long quizId) { instance.quizId = quizId; return this; }
        public Builder examId(Long examId) { instance.examId = examId; return this; }
        public Builder answers(List<AnswerDto> answers) { instance.answers = answers; return this; }
        public Builder correctAnswerCount(Integer correctAnswerCount) { instance.correctAnswerCount = correctAnswerCount; return this; }
        public QuestionDto build() { return instance; }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getQuestionText() { return questionText; }
    public void setQuestionText(String questionText) { this.questionText = questionText; }
    public Question.QuestionType getQuestionType() { return questionType; }
    public void setQuestionType(Question.QuestionType questionType) { this.questionType = questionType; }
    public Integer getPoints() { return points; }
    public void setPoints(Integer points) { this.points = points; }
    public Integer getOrderIndex() { return orderIndex; }
    public void setOrderIndex(Integer orderIndex) { this.orderIndex = orderIndex; }
    public Long getQuizId() { return quizId; }
    public void setQuizId(Long quizId) { this.quizId = quizId; }
    public Long getExamId() { return examId; }
    public void setExamId(Long examId) { this.examId = examId; }
    public List<AnswerDto> getAnswers() { return answers; }
    public void setAnswers(List<AnswerDto> answers) { this.answers = answers; }
    public Integer getCorrectAnswerCount() { return correctAnswerCount; }
    public void setCorrectAnswerCount(Integer correctAnswerCount) { this.correctAnswerCount = correctAnswerCount; }
}
