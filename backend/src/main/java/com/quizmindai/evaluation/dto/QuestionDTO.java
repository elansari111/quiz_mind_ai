package com.quizmindai.evaluation.dto;

import com.quizmindai.evaluation.entity.TypeQuestion;

public class QuestionDTO {

    private Long id;
    private String texte;
    private TypeQuestion type;
    private String options;
    private String reponseCorrecte;
    private Integer points;
    private Long quizId;

    public QuestionDTO() {}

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
    public Long getQuizId() { return quizId; }
    public void setQuizId(Long quizId) { this.quizId = quizId; }
}
