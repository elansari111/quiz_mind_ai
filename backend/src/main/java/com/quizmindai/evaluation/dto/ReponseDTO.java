package com.quizmindai.evaluation.dto;

public class ReponseDTO {

    private Long questionId;
    private String reponse;

    public ReponseDTO() {}

    public ReponseDTO(Long questionId, String reponse) {
        this.questionId = questionId;
        this.reponse = reponse;
    }

    public Long getQuestionId() { return questionId; }
    public void setQuestionId(Long questionId) { this.questionId = questionId; }
    public String getReponse() { return reponse; }
    public void setReponse(String reponse) { this.reponse = reponse; }
}
