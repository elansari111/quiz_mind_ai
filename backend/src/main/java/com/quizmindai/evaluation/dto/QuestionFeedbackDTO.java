package com.quizmindai.evaluation.dto;

public class QuestionFeedbackDTO {

    private Long questionId;
    private String texte;
    private String reponseSoumise;
    private String reponseCorrecte;
    private boolean correct;
    private int pointsObtenus;
    private int pointsMax;

    public QuestionFeedbackDTO() {}

    public Long getQuestionId() { return questionId; }
    public void setQuestionId(Long questionId) { this.questionId = questionId; }
    public String getTexte() { return texte; }
    public void setTexte(String texte) { this.texte = texte; }
    public String getReponseSoumise() { return reponseSoumise; }
    public void setReponseSoumise(String reponseSoumise) { this.reponseSoumise = reponseSoumise; }
    public String getReponseCorrecte() { return reponseCorrecte; }
    public void setReponseCorrecte(String reponseCorrecte) { this.reponseCorrecte = reponseCorrecte; }
    public boolean isCorrect() { return correct; }
    public void setCorrect(boolean correct) { this.correct = correct; }
    public int getPointsObtenus() { return pointsObtenus; }
    public void setPointsObtenus(int pointsObtenus) { this.pointsObtenus = pointsObtenus; }
    public int getPointsMax() { return pointsMax; }
    public void setPointsMax(int pointsMax) { this.pointsMax = pointsMax; }
}
