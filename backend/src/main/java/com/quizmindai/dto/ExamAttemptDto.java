package com.quizmindai.dto;

import com.quizmindai.entity.Submission.SubmissionStatus;

import java.time.LocalDateTime;

public class ExamAttemptDto {

    private Long submissionId;
    private Long studentId;
    private String studentName;
    private SubmissionStatus status;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private Long remainingTimeSeconds;
    private Integer score;
    private Integer maxScore;
    private Double percentage;
    private Integer answeredQuestions;
    private Integer totalQuestions;
    private Long completionDurationSeconds;

    public ExamAttemptDto() {}

    public Long getSubmissionId() { return submissionId; }
    public void setSubmissionId(Long submissionId) { this.submissionId = submissionId; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public SubmissionStatus getStatus() { return status; }
    public void setStatus(SubmissionStatus status) { this.status = status; }
    public LocalDateTime getStartedAt() { return startedAt; }
    public void setStartedAt(LocalDateTime startedAt) { this.startedAt = startedAt; }
    public LocalDateTime getCompletedAt() { return completedAt; }
    public void setCompletedAt(LocalDateTime completedAt) { this.completedAt = completedAt; }
    public Long getRemainingTimeSeconds() { return remainingTimeSeconds; }
    public void setRemainingTimeSeconds(Long remainingTimeSeconds) { this.remainingTimeSeconds = remainingTimeSeconds; }
    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }
    public Integer getMaxScore() { return maxScore; }
    public void setMaxScore(Integer maxScore) { this.maxScore = maxScore; }
    public Double getPercentage() { return percentage; }
    public void setPercentage(Double percentage) { this.percentage = percentage; }
    public Integer getAnsweredQuestions() { return answeredQuestions; }
    public void setAnsweredQuestions(Integer answeredQuestions) { this.answeredQuestions = answeredQuestions; }
    public Integer getTotalQuestions() { return totalQuestions; }
    public void setTotalQuestions(Integer totalQuestions) { this.totalQuestions = totalQuestions; }
    public Long getCompletionDurationSeconds() { return completionDurationSeconds; }
    public void setCompletionDurationSeconds(Long completionDurationSeconds) {
        this.completionDurationSeconds = completionDurationSeconds;
    }
}
