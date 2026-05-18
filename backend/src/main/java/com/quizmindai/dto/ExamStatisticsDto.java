package com.quizmindai.dto;

public class ExamStatisticsDto {

    private Long examId;
    private String examTitle;
    private int activeStudentsCount;
    private int finishedStudentsCount;
    private int totalStudentsCount;
    private Double averageScore;
    private Double averagePercentage;
    private Integer highestScore;
    private Double highestPercentage;

    public ExamStatisticsDto() {}

    public Long getExamId() { return examId; }
    public void setExamId(Long examId) { this.examId = examId; }
    public String getExamTitle() { return examTitle; }
    public void setExamTitle(String examTitle) { this.examTitle = examTitle; }
    public int getActiveStudentsCount() { return activeStudentsCount; }
    public void setActiveStudentsCount(int activeStudentsCount) { this.activeStudentsCount = activeStudentsCount; }
    public int getFinishedStudentsCount() { return finishedStudentsCount; }
    public void setFinishedStudentsCount(int finishedStudentsCount) { this.finishedStudentsCount = finishedStudentsCount; }
    public int getTotalStudentsCount() { return totalStudentsCount; }
    public void setTotalStudentsCount(int totalStudentsCount) { this.totalStudentsCount = totalStudentsCount; }
    public Double getAverageScore() { return averageScore; }
    public void setAverageScore(Double averageScore) { this.averageScore = averageScore; }
    public Double getAveragePercentage() { return averagePercentage; }
    public void setAveragePercentage(Double averagePercentage) { this.averagePercentage = averagePercentage; }
    public Integer getHighestScore() { return highestScore; }
    public void setHighestScore(Integer highestScore) { this.highestScore = highestScore; }
    public Double getHighestPercentage() { return highestPercentage; }
    public void setHighestPercentage(Double highestPercentage) { this.highestPercentage = highestPercentage; }
}
