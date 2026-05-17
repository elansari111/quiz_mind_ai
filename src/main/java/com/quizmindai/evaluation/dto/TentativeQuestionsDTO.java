package com.quizmindai.evaluation.dto;

import com.quizmindai.evaluation.entity.StatutTentative;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TentativeQuestionsDTO {

    private Long tentativeId;
    private Long quizId;
    private String titre;
    private StatutTentative statut;
    private LocalDateTime dateDebut;
    private Integer dureeMinutes;
    private LocalDateTime deadline;
    private Long timeLeftSeconds;
    private List<QuestionDTO> questions = new ArrayList<>();

    public TentativeQuestionsDTO() {}

    public Long getTentativeId() { return tentativeId; }
    public void setTentativeId(Long tentativeId) { this.tentativeId = tentativeId; }
    public Long getQuizId() { return quizId; }
    public void setQuizId(Long quizId) { this.quizId = quizId; }
    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }
    public StatutTentative getStatut() { return statut; }
    public void setStatut(StatutTentative statut) { this.statut = statut; }
    public LocalDateTime getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDateTime dateDebut) { this.dateDebut = dateDebut; }
    public Integer getDureeMinutes() { return dureeMinutes; }
    public void setDureeMinutes(Integer dureeMinutes) { this.dureeMinutes = dureeMinutes; }
    public LocalDateTime getDeadline() { return deadline; }
    public void setDeadline(LocalDateTime deadline) { this.deadline = deadline; }
    public Long getTimeLeftSeconds() { return timeLeftSeconds; }
    public void setTimeLeftSeconds(Long timeLeftSeconds) { this.timeLeftSeconds = timeLeftSeconds; }
    public List<QuestionDTO> getQuestions() { return questions; }
    public void setQuestions(List<QuestionDTO> questions) { this.questions = questions; }
}
