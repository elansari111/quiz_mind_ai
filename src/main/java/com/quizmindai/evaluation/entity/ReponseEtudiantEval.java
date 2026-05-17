package com.quizmindai.evaluation.entity;

import jakarta.persistence.*;

@Entity(name = "EvalReponseEtudiant")
@Table(name = "eval_reponses_etudiant")
public class ReponseEtudiantEval {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "tentative_id", nullable = false)
    private TentativeQuiz tentative;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "question_id", nullable = false)
    private QuestionEval question;

    @Column(columnDefinition = "TEXT")
    private String reponse;

    public ReponseEtudiantEval() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public TentativeQuiz getTentative() { return tentative; }
    public void setTentative(TentativeQuiz tentative) { this.tentative = tentative; }
    public QuestionEval getQuestion() { return question; }
    public void setQuestion(QuestionEval question) { this.question = question; }
    public String getReponse() { return reponse; }
    public void setReponse(String reponse) { this.reponse = reponse; }
}
