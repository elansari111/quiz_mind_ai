package com.quizmindai.evaluation.dto;

import java.time.LocalDateTime;

public class StudentRowDTO {

    private Long etudiantId;
    private String etudiantNom;
    private String statutLabel;
    private String statutCode;
    private Long tentativeId;
    private Integer score;
    private LocalDateTime dateDebut;
    private LocalDateTime dateFin;

    public StudentRowDTO() {}

    public Long getEtudiantId() { return etudiantId; }
    public void setEtudiantId(Long etudiantId) { this.etudiantId = etudiantId; }
    public String getEtudiantNom() { return etudiantNom; }
    public void setEtudiantNom(String etudiantNom) { this.etudiantNom = etudiantNom; }
    public String getStatutLabel() { return statutLabel; }
    public void setStatutLabel(String statutLabel) { this.statutLabel = statutLabel; }
    public String getStatutCode() { return statutCode; }
    public void setStatutCode(String statutCode) { this.statutCode = statutCode; }
    public Long getTentativeId() { return tentativeId; }
    public void setTentativeId(Long tentativeId) { this.tentativeId = tentativeId; }
    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }
    public LocalDateTime getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDateTime dateDebut) { this.dateDebut = dateDebut; }
    public LocalDateTime getDateFin() { return dateFin; }
    public void setDateFin(LocalDateTime dateFin) { this.dateFin = dateFin; }
}
