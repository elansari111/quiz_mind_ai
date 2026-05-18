package com.quizmindai.evaluation.dto;

import com.quizmindai.evaluation.entity.StatutTentative;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class TentativeDetailDTO {

    private Long tentativeId;
    private Long quizId;
    private String quizTitre;
    private Long etudiantId;
    private String etudiantNom;
    private StatutTentative statut;
    private Integer score;
    private Integer totalPoints;
    private LocalDateTime dateDebut;
    private LocalDateTime dateFin;
    private List<QuestionFeedbackDTO> reponses = new ArrayList<>();

    public TentativeDetailDTO() {}

    public Long getTentativeId() { return tentativeId; }
    public void setTentativeId(Long tentativeId) { this.tentativeId = tentativeId; }
    public Long getQuizId() { return quizId; }
    public void setQuizId(Long quizId) { this.quizId = quizId; }
    public String getQuizTitre() { return quizTitre; }
    public void setQuizTitre(String quizTitre) { this.quizTitre = quizTitre; }
    public Long getEtudiantId() { return etudiantId; }
    public void setEtudiantId(Long etudiantId) { this.etudiantId = etudiantId; }
    public String getEtudiantNom() { return etudiantNom; }
    public void setEtudiantNom(String etudiantNom) { this.etudiantNom = etudiantNom; }
    public StatutTentative getStatut() { return statut; }
    public void setStatut(StatutTentative statut) { this.statut = statut; }
    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }
    public Integer getTotalPoints() { return totalPoints; }
    public void setTotalPoints(Integer totalPoints) { this.totalPoints = totalPoints; }
    public LocalDateTime getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDateTime dateDebut) { this.dateDebut = dateDebut; }
    public LocalDateTime getDateFin() { return dateFin; }
    public void setDateFin(LocalDateTime dateFin) { this.dateFin = dateFin; }
    public List<QuestionFeedbackDTO> getReponses() { return reponses; }
    public void setReponses(List<QuestionFeedbackDTO> reponses) { this.reponses = reponses; }
}
