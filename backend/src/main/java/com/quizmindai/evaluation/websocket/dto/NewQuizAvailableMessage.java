package com.quizmindai.evaluation.websocket.dto;

import java.time.LocalDateTime;

public class NewQuizAvailableMessage {

    private String event = "newQuizAvailable";
    private Long quizId;
    private String titre;
    private LocalDateTime dateDebut;
    private Integer dureeMinutes;

    public NewQuizAvailableMessage() {}

    public NewQuizAvailableMessage(Long quizId, String titre, LocalDateTime dateDebut, Integer dureeMinutes) {
        this.quizId = quizId;
        this.titre = titre;
        this.dateDebut = dateDebut;
        this.dureeMinutes = dureeMinutes;
    }

    public String getEvent() { return event; }
    public void setEvent(String event) { this.event = event; }
    public Long getQuizId() { return quizId; }
    public void setQuizId(Long quizId) { this.quizId = quizId; }
    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }
    public LocalDateTime getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDateTime dateDebut) { this.dateDebut = dateDebut; }
    public Integer getDureeMinutes() { return dureeMinutes; }
    public void setDureeMinutes(Integer dureeMinutes) { this.dureeMinutes = dureeMinutes; }
}
