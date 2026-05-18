package com.quizmindai.evaluation.dto;

public class QuizStatisticsDTO {

    private Long quizId;
    private String quizTitre;
    private int activeStudentsCount;
    private int finishedStudentsCount;
    private int totalStudentsCount;
    private Double averageScore;
    private Double averagePercentage;
    private Integer highestScore;

    public QuizStatisticsDTO() {}

    public Long getQuizId() { return quizId; }
    public void setQuizId(Long quizId) { this.quizId = quizId; }
    public String getQuizTitre() { return quizTitre; }
    public void setQuizTitre(String quizTitre) { this.quizTitre = quizTitre; }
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
}
