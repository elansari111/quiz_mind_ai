package com.quizmindai.evaluation.dto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TeacherQuizWithStudentsDTO {

    private Long id;
    private String titre;
    private String description;
    private Integer dureeMinutes;
    private LocalDateTime dateDebut;
    private Boolean actif;
    private List<StudentRowDTO> etudiants = new ArrayList<>();

    public TeacherQuizWithStudentsDTO() {}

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
    public Boolean getActif() { return actif; }
    public void setActif(Boolean actif) { this.actif = actif; }
    public List<StudentRowDTO> getEtudiants() { return etudiants; }
    public void setEtudiants(List<StudentRowDTO> etudiants) { this.etudiants = etudiants; }
}
