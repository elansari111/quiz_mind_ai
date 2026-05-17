package com.quizmindai.evaluation.dto;

import java.time.LocalDateTime;

public class TeacherQuizSummaryDTO {

    private Long id;
    private String titre;
    private String description;
    private Integer dureeMinutes;
    private LocalDateTime dateDebut;
    private LocalDateTime dateCreation;
    private Boolean actif;
    private int nombreTentatives;

    public TeacherQuizSummaryDTO() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Integer getDureeMinutes() { return dureeMinutes; }
    public void setDureeMinutes(Integer dureeMinutes) { this.dureeMinutes = dureeMinutes; }
    public LocalDateTime getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDateTime dateDebut) { this.dateDebut = dateDebut; }
    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }
    public Boolean getActif() { return actif; }
    public void setActif(Boolean actif) { this.actif = actif; }
    public int getNombreTentatives() { return nombreTentatives; }
    public void setNombreTentatives(int nombreTentatives) { this.nombreTentatives = nombreTentatives; }
}
