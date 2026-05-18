package com.quizmindai.dto;

import com.quizmindai.entity.Submission.SubmissionStatus;

public class ExamLeaderboardEntryDto {

    private int rank;
    private Long studentId;
    private String studentName;
    private Integer score;
    private Double percentage;
    private Long completionDurationSeconds;
    private SubmissionStatus status;

    public ExamLeaderboardEntryDto() {}

    public int getRank() { return rank; }
    public void setRank(int rank) { this.rank = rank; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }
    public Double getPercentage() { return percentage; }
    public void setPercentage(Double percentage) { this.percentage = percentage; }
    public Long getCompletionDurationSeconds() { return completionDurationSeconds; }
    public void setCompletionDurationSeconds(Long completionDurationSeconds) {
        this.completionDurationSeconds = completionDurationSeconds;
    }
    public SubmissionStatus getStatus() { return status; }
    public void setStatus(SubmissionStatus status) { this.status = status; }
}
