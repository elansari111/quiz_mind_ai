package com.quizmindai.evaluation.dto;

import com.quizmindai.evaluation.entity.StatutTentative;

import java.time.LocalDateTime;

public class TentativeQuizDTO {

    private Long id;
    private Long etudiantId;
    private Long quizId;
    private LocalDateTime dateDebut;
    private LocalDateTime dateFin;
    private StatutTentative statut;
    private Integer score;

    public TentativeQuizDTO() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getEtudiantId() { return etudiantId; }
    public void setEtudiantId(Long etudiantId) { this.etudiantId = etudiantId; }
    public Long getQuizId() { return quizId; }
    public void setQuizId(Long quizId) { this.quizId = quizId; }
    public LocalDateTime getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDateTime dateDebut) { this.dateDebut = dateDebut; }
    public LocalDateTime getDateFin() { return dateFin; }
    public void setDateFin(LocalDateTime dateFin) { this.dateFin = dateFin; }
    public StatutTentative getStatut() { return statut; }
    public void setStatut(StatutTentative statut) { this.statut = statut; }
    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }
}
