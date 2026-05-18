package com.quizmindai.dto;

import com.quizmindai.entity.Submission;
import java.time.LocalDateTime;
import java.util.List;

public class SubmissionDto {

    private Long id;
    private LocalDateTime startedAt;
    private LocalDateTime submittedAt;
    private Integer totalScore;
    private Integer maxScore;
    private Double percentageScore;
    private String feedbackIA;
    private Submission.SubmissionStatus status;
    private Long studentId;
    private String studentFirstName;
    private String studentLastName;
    private Long quizId;
    private String quizTitle;
    private Long examId;
    private String examTitle;
    private List<StudentAnswerDto> studentAnswers;
    private Integer answeredQuestions;
    private Integer totalQuestions;
    private Long remainingTimeSeconds;

    public SubmissionDto() {}

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private SubmissionDto instance = new SubmissionDto();

        public Builder id(Long id) { instance.id = id; return this; }
        public Builder startedAt(LocalDateTime startedAt) { instance.startedAt = startedAt; return this; }
        public Builder submittedAt(LocalDateTime submittedAt) { instance.submittedAt = submittedAt; return this; }
        public Builder totalScore(Integer totalScore) { instance.totalScore = totalScore; return this; }
        public Builder maxScore(Integer maxScore) { instance.maxScore = maxScore; return this; }
        public Builder percentageScore(Double percentageScore) { instance.percentageScore = percentageScore; return this; }
        public Builder feedbackIA(String feedbackIA) { instance.feedbackIA = feedbackIA; return this; }
        public Builder status(Submission.SubmissionStatus status) { instance.status = status; return this; }
        public Builder studentId(Long studentId) { instance.studentId = studentId; return this; }
        public Builder studentFirstName(String studentFirstName) { instance.studentFirstName = studentFirstName; return this; }
        public Builder studentLastName(String studentLastName) { instance.studentLastName = studentLastName; return this; }
        public Builder quizId(Long quizId) { instance.quizId = quizId; return this; }
        public Builder quizTitle(String quizTitle) { instance.quizTitle = quizTitle; return this; }
        public Builder examId(Long examId) { instance.examId = examId; return this; }
        public Builder examTitle(String examTitle) { instance.examTitle = examTitle; return this; }
        public Builder studentAnswers(List<StudentAnswerDto> studentAnswers) { instance.studentAnswers = studentAnswers; return this; }
        public Builder answeredQuestions(Integer answeredQuestions) { instance.answeredQuestions = answeredQuestions; return this; }
        public Builder totalQuestions(Integer totalQuestions) { instance.totalQuestions = totalQuestions; return this; }

        public SubmissionDto build() { return instance; }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDateTime getStartedAt() { return startedAt; }
    public void setStartedAt(LocalDateTime startedAt) { this.startedAt = startedAt; }
    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(LocalDateTime submittedAt) { this.submittedAt = submittedAt; }
    public Integer getTotalScore() { return totalScore; }
    public void setTotalScore(Integer totalScore) { this.totalScore = totalScore; }
    public Integer getMaxScore() { return maxScore; }
    public void setMaxScore(Integer maxScore) { this.maxScore = maxScore; }
    public Double getPercentageScore() { return percentageScore; }
    public void setPercentageScore(Double percentageScore) { this.percentageScore = percentageScore; }
    public String getFeedbackIA() { return feedbackIA; }
    public void setFeedbackIA(String feedbackIA) { this.feedbackIA = feedbackIA; }
    public Submission.SubmissionStatus getStatus() { return status; }
    public void setStatus(Submission.SubmissionStatus status) { this.status = status; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public String getStudentFirstName() { return studentFirstName; }
    public void setStudentFirstName(String studentFirstName) { this.studentFirstName = studentFirstName; }
    public String getStudentLastName() { return studentLastName; }
    public void setStudentLastName(String studentLastName) { this.studentLastName = studentLastName; }
    public Long getQuizId() { return quizId; }
    public void setQuizId(Long quizId) { this.quizId = quizId; }
    public String getQuizTitle() { return quizTitle; }
    public void setQuizTitle(String quizTitle) { this.quizTitle = quizTitle; }
    public Long getExamId() { return examId; }
    public void setExamId(Long examId) { this.examId = examId; }
    public String getExamTitle() { return examTitle; }
    public void setExamTitle(String examTitle) { this.examTitle = examTitle; }
    public List<StudentAnswerDto> getStudentAnswers() { return studentAnswers; }
    public void setStudentAnswers(List<StudentAnswerDto> studentAnswers) { this.studentAnswers = studentAnswers; }
    public Integer getAnsweredQuestions() { return answeredQuestions; }
    public void setAnsweredQuestions(Integer answeredQuestions) { this.answeredQuestions = answeredQuestions; }
    public Integer getTotalQuestions() { return totalQuestions; }
    public void setTotalQuestions(Integer totalQuestions) { this.totalQuestions = totalQuestions; }
    public Long getRemainingTimeSeconds() { return remainingTimeSeconds; }
    public void setRemainingTimeSeconds(Long remainingTimeSeconds) { this.remainingTimeSeconds = remainingTimeSeconds; }
}
