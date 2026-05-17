package com.quizmindai.evaluation.entity;

import jakarta.persistence.*;

@Entity(name = "EvalQuestion")
@Table(name = "eval_questions")
public class QuestionEval {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String texte;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TypeQuestion type;

    /** Options sérialisées (JSON ou liste séparée par |) pour QCM / Vrai-Faux */
    @Column(columnDefinition = "TEXT")
    private String options;

    @Column(name = "reponse_correcte", nullable = false, columnDefinition = "TEXT")
    private String reponseCorrecte;

    @Column(nullable = false)
    private Integer points = 1;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "quiz_id", nullable = false)
    private QuizEval quiz;

    public QuestionEval() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getTexte() { return texte; }
    public void setTexte(String texte) { this.texte = texte; }
    public TypeQuestion getType() { return type; }
    public void setType(TypeQuestion type) { this.type = type; }
    public String getOptions() { return options; }
    public void setOptions(String options) { this.options = options; }
    public String getReponseCorrecte() { return reponseCorrecte; }
    public void setReponseCorrecte(String reponseCorrecte) { this.reponseCorrecte = reponseCorrecte; }
    public Integer getPoints() { return points; }
    public void setPoints(Integer points) { this.points = points; }
    public QuizEval getQuiz() { return quiz; }
    public void setQuiz(QuizEval quiz) { this.quiz = quiz; }
    public Long getQuizId() {
        return quiz != null ? quiz.getId() : null;
    }
}
