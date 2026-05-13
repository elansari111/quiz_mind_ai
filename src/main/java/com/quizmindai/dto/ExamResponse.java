package com.quizmindai.dto;

import com.quizmindai.entity.Exam.ExamStatus;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DTO de réponse pour un examen.
 */
public class ExamResponse {

    private Long id;
    private String title;
    private String description;
    private LocalDateTime dateDebut;
    private LocalDateTime dateFin;
    private Integer durationMinutes;
    private ExamStatus statut;
    private Long createdById;
    private String createdByName;
    private LocalDateTime createdAt;
    private int totalQuestions;
    private int totalSubmissions;

    // Builder
    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private ExamResponse r = new ExamResponse();
        public Builder id(Long id) { r.id = id; return this; }
        public Builder title(String t) { r.title = t; return this; }
        public Builder description(String d) { r.description = d; return this; }
        public Builder dateDebut(LocalDateTime d) { r.dateDebut = d; return this; }
        public Builder dateFin(LocalDateTime d) { r.dateFin = d; return this; }
        public Builder durationMinutes(Integer m) { r.durationMinutes = m; return this; }
        public Builder statut(ExamStatus s) { r.statut = s; return this; }
        public Builder createdById(Long id) { r.createdById = id; return this; }
        public Builder createdByName(String n) { r.createdByName = n; return this; }
        public Builder createdAt(LocalDateTime c) { r.createdAt = c; return this; }
        public Builder totalQuestions(int q) { r.totalQuestions = q; return this; }
        public Builder totalSubmissions(int s) { r.totalSubmissions = s; return this; }
        public ExamResponse build() { return r; }
    }

    // Getters
    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public LocalDateTime getDateDebut() { return dateDebut; }
    public LocalDateTime getDateFin() { return dateFin; }
    public Integer getDurationMinutes() { return durationMinutes; }
    public ExamStatus getStatut() { return statut; }
    public Long getCreatedById() { return createdById; }
    public String getCreatedByName() { return createdByName; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public int getTotalQuestions() { return totalQuestions; }
    public int getTotalSubmissions() { return totalSubmissions; }
}
