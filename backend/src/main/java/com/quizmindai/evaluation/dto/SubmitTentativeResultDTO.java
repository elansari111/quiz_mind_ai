package com.quizmindai.evaluation.dto;

import com.quizmindai.evaluation.entity.StatutTentative;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class SubmitTentativeResultDTO {

    private Long tentativeId;
    private Long quizId;
    private StatutTentative statut;
    private Integer score;
    private Integer totalPoints;
    private LocalDateTime dateFin;
    private List<QuestionFeedbackDTO> feedback = new ArrayList<>();
    private Integer rank;
    private Integer leaderboardSize;

    public SubmitTentativeResultDTO() {}

    public Long getTentativeId() { return tentativeId; }
    public void setTentativeId(Long tentativeId) { this.tentativeId = tentativeId; }
    public Long getQuizId() { return quizId; }
    public void setQuizId(Long quizId) { this.quizId = quizId; }
    public StatutTentative getStatut() { return statut; }
    public void setStatut(StatutTentative statut) { this.statut = statut; }
    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }
    public Integer getTotalPoints() { return totalPoints; }
    public void setTotalPoints(Integer totalPoints) { this.totalPoints = totalPoints; }
    public LocalDateTime getDateFin() { return dateFin; }
    public void setDateFin(LocalDateTime dateFin) { this.dateFin = dateFin; }
    public List<QuestionFeedbackDTO> getFeedback() { return feedback; }
    public void setFeedback(List<QuestionFeedbackDTO> feedback) { this.feedback = feedback; }
    public Integer getRank() { return rank; }
    public void setRank(Integer rank) { this.rank = rank; }
    public Integer getLeaderboardSize() { return leaderboardSize; }
    public void setLeaderboardSize(Integer leaderboardSize) { this.leaderboardSize = leaderboardSize; }
}
