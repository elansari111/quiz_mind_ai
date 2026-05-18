package com.quizmindai.evaluation.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity(name = "EvalTentativeQuiz")
@Table(name = "eval_tentatives_quiz")
public class TentativeQuiz {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "etudiant_id", nullable = false)
    private Utilisateur etudiant;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "quiz_id", nullable = false)
    private QuizEval quiz;

    @Column(name = "date_debut", nullable = false)
    private LocalDateTime dateDebut;

    @Column(name = "date_fin")
    private LocalDateTime dateFin;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutTentative statut = StatutTentative.EN_COURS;

    @Column
    private Integer score;

    /** Identifiant d'onglet (anti multi-fenêtre). */
    @Column(name = "tab_session_id", length = 64)
    private String tabSessionId;

    @OneToMany(mappedBy = "tentative", cascade = CascadeType.ALL, orphanRemoval = true)
    private java.util.List<ReponseEtudiantEval> reponses = new java.util.ArrayList<>();

    public TentativeQuiz() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Utilisateur getEtudiant() { return etudiant; }
    public void setEtudiant(Utilisateur etudiant) { this.etudiant = etudiant; }
    public Long getEtudiantId() {
        return etudiant != null ? etudiant.getId() : null;
    }
    public QuizEval getQuiz() { return quiz; }
    public void setQuiz(QuizEval quiz) { this.quiz = quiz; }
    public Long getQuizId() {
        return quiz != null ? quiz.getId() : null;
    }
    public LocalDateTime getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDateTime dateDebut) { this.dateDebut = dateDebut; }
    public LocalDateTime getDateFin() { return dateFin; }
    public void setDateFin(LocalDateTime dateFin) { this.dateFin = dateFin; }
    public StatutTentative getStatut() { return statut; }
    public void setStatut(StatutTentative statut) { this.statut = statut; }
    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }
    public String getTabSessionId() { return tabSessionId; }
    public void setTabSessionId(String tabSessionId) { this.tabSessionId = tabSessionId; }
    public java.util.List<ReponseEtudiantEval> getReponses() { return reponses; }
    public void setReponses(java.util.List<ReponseEtudiantEval> reponses) { this.reponses = reponses; }
}
