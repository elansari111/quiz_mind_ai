package com.quizmindai.evaluation.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity(name = "EvalQuiz")
@Table(name = "eval_quizzes")
public class QuizEval {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String titre;

    @Column(length = 1000)
    private String description;

    @Column(name = "duree_minutes", nullable = false)
    private Integer dureeMinutes;

    @Column(name = "date_creation", nullable = false)
    private LocalDateTime dateCreation;

    @Column(name = "date_debut", nullable = false)
    private LocalDateTime dateDebut;

    /** Fenêtre du quiz : dateDebut passée et avant dateDebut + dureeMinutes (mis à jour par scheduler). */
    @Column(name = "actif", nullable = false)
    private Boolean actif = false;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "professeur_id", nullable = false)
    private Utilisateur professeur;

    @OneToMany(mappedBy = "quiz", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<QuestionEval> questions = new ArrayList<>();

    @OneToMany(mappedBy = "quiz", cascade = CascadeType.ALL)
    private List<TentativeQuiz> tentatives = new ArrayList<>();

    public QuizEval() {}

    @PrePersist
    protected void onCreate() {
        if (dateCreation == null) {
            dateCreation = LocalDateTime.now();
        }
        refreshActif();
    }

    @PreUpdate
    protected void onUpdate() {
        refreshActif();
    }

    /** Recalcule actif : date de début passée et avant la deadline globale du quiz. */
    public void refreshActif() {
        if (dateDebut == null || dureeMinutes == null) {
            this.actif = false;
            return;
        }
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime deadline = dateDebut.plusMinutes(dureeMinutes);
        this.actif = !now.isBefore(dateDebut) && now.isBefore(deadline);
    }

    public LocalDateTime getDeadlineGlobale() {
        return dateDebut != null && dureeMinutes != null
                ? dateDebut.plusMinutes(dureeMinutes)
                : null;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Integer getDureeMinutes() { return dureeMinutes; }
    public void setDureeMinutes(Integer dureeMinutes) { this.dureeMinutes = dureeMinutes; }
    public LocalDateTime getDateCreation() { return dateCreation; }
    public void setDateCreation(LocalDateTime dateCreation) { this.dateCreation = dateCreation; }
    public LocalDateTime getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDateTime dateDebut) { this.dateDebut = dateDebut; }
    public Boolean getActif() { return actif; }
    public void setActif(Boolean actif) { this.actif = actif; }
    public Utilisateur getProfesseur() { return professeur; }
    public void setProfesseur(Utilisateur professeur) { this.professeur = professeur; }
    public Long getProfesseurId() {
        return professeur != null ? professeur.getId() : null;
    }
    public List<QuestionEval> getQuestions() { return questions; }
    public void setQuestions(List<QuestionEval> questions) { this.questions = questions; }
    public List<TentativeQuiz> getTentatives() { return tentatives; }
    public void setTentatives(List<TentativeQuiz> tentatives) { this.tentatives = tentatives; }
}
