package com.quizmindai.evaluation.dto;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Quiz présenté à l'étudiant : questions sans réponses correctes. */
public class QuizEtudiantDTO {

    private Long id;
    private String titre;
    private String description;
    private Integer dureeMinutes;
    private LocalDateTime dateDebut;
    private Long tentativeId;
    private LocalDateTime tentativeDateDebut;
    private List<QuestionDTO> questions = new ArrayList<>();

    public QuizEtudiantDTO() {}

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
    public Long getTentativeId() { return tentativeId; }
    public void setTentativeId(Long tentativeId) { this.tentativeId = tentativeId; }
    public LocalDateTime getTentativeDateDebut() { return tentativeDateDebut; }
    public void setTentativeDateDebut(LocalDateTime tentativeDateDebut) {
        this.tentativeDateDebut = tentativeDateDebut;
    }
    public List<QuestionDTO> getQuestions() { return questions; }
    public void setQuestions(List<QuestionDTO> questions) { this.questions = questions; }
}
