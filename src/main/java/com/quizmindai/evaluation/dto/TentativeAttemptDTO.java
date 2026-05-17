package com.quizmindai.evaluation.dto;

import com.quizmindai.evaluation.entity.StatutTentative;

import java.time.LocalDateTime;

public class TentativeAttemptDTO {

    private Long tentativeId;
    private Long etudiantId;
    private String etudiantNom;
    private StatutTentative statut;
    private LocalDateTime dateDebut;
    private LocalDateTime dateFin;
    private Integer score;

    public TentativeAttemptDTO() {}

    public Long getTentativeId() { return tentativeId; }
    public void setTentativeId(Long tentativeId) { this.tentativeId = tentativeId; }
    public Long getEtudiantId() { return etudiantId; }
    public void setEtudiantId(Long etudiantId) { this.etudiantId = etudiantId; }
    public String getEtudiantNom() { return etudiantNom; }
    public void setEtudiantNom(String etudiantNom) { this.etudiantNom = etudiantNom; }
    public StatutTentative getStatut() { return statut; }
    public void setStatut(StatutTentative statut) { this.statut = statut; }
    public LocalDateTime getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDateTime dateDebut) { this.dateDebut = dateDebut; }
    public LocalDateTime getDateFin() { return dateFin; }
    public void setDateFin(LocalDateTime dateFin) { this.dateFin = dateFin; }
    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }
}
