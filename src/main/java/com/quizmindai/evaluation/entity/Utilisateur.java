package com.quizmindai.evaluation.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity(name = "EvalUtilisateur")
@Table(name = "eval_utilisateurs")
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String nom;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RoleUtilisateur role;

    @OneToMany(mappedBy = "professeur", cascade = CascadeType.ALL)
    private List<QuizEval> quizzesCrees = new ArrayList<>();

    @OneToMany(mappedBy = "etudiant", cascade = CascadeType.ALL)
    private List<TentativeQuiz> tentatives = new ArrayList<>();

    public Utilisateur() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public RoleUtilisateur getRole() { return role; }
    public void setRole(RoleUtilisateur role) { this.role = role; }
    public List<QuizEval> getQuizzesCrees() { return quizzesCrees; }
    public void setQuizzesCrees(List<QuizEval> quizzesCrees) { this.quizzesCrees = quizzesCrees; }
    public List<TentativeQuiz> getTentatives() { return tentatives; }
    public void setTentatives(List<TentativeQuiz> tentatives) { this.tentatives = tentatives; }
}
