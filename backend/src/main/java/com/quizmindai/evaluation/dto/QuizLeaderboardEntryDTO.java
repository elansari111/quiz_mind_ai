package com.quizmindai.evaluation.dto;

import com.quizmindai.evaluation.entity.StatutTentative;

public class QuizLeaderboardEntryDTO {

    private int rank;
    private Long studentId;
    private String studentName;
    private Long tentativeId;
    private Integer score;
    private Integer totalPoints;
    private Double percentage;
    private Long completionDurationSeconds;
    private StatutTentative statut;

    public QuizLeaderboardEntryDTO() {}

    public int getRank() { return rank; }
    public void setRank(int rank) { this.rank = rank; }
    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public Long getTentativeId() { return tentativeId; }
    public void setTentativeId(Long tentativeId) { this.tentativeId = tentativeId; }
    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }
    public Integer getTotalPoints() { return totalPoints; }
    public void setTotalPoints(Integer totalPoints) { this.totalPoints = totalPoints; }
    public Double getPercentage() { return percentage; }
    public void setPercentage(Double percentage) { this.percentage = percentage; }
    public Long getCompletionDurationSeconds() { return completionDurationSeconds; }
    public void setCompletionDurationSeconds(Long completionDurationSeconds) {
        this.completionDurationSeconds = completionDurationSeconds;
    }
    public StatutTentative getStatut() { return statut; }
    public void setStatut(StatutTentative statut) { this.statut = statut; }
}
