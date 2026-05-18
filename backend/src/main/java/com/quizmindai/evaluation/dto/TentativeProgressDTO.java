package com.quizmindai.evaluation.dto;

public class TentativeProgressDTO {

    private int answeredCount;
    private int totalQuestions;

    public TentativeProgressDTO() {}

    public TentativeProgressDTO(int answeredCount, int totalQuestions) {
        this.answeredCount = answeredCount;
        this.totalQuestions = totalQuestions;
    }

    public int getAnsweredCount() { return answeredCount; }
    public void setAnsweredCount(int answeredCount) { this.answeredCount = answeredCount; }
    public int getTotalQuestions() { return totalQuestions; }
    public void setTotalQuestions(int totalQuestions) { this.totalQuestions = totalQuestions; }
}
