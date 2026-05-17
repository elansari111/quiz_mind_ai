package com.quizmindai.dto;

import jakarta.validation.constraints.NotEmpty;
import java.util.List;

public class SubmissionRequest {

    private Long quizId;
    private Long examId;

    @NotEmpty(message = "Les réponses sont requises")
    private List<StudentAnswerDto> answers;

    public SubmissionRequest() {}

    public Long getQuizId() { return quizId; }
    public void setQuizId(Long quizId) { this.quizId = quizId; }
    public Long getExamId() { return examId; }
    public void setExamId(Long examId) { this.examId = examId; }
    public List<StudentAnswerDto> getAnswers() { return answers; }
    public void setAnswers(List<StudentAnswerDto> answers) { this.answers = answers; }
}
