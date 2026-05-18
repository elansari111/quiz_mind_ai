package com.quizmindai.evaluation.dto;

import java.util.ArrayList;
import java.util.List;

public class StudentQuizzesResponseDTO {

    private Long studentId;
    private List<StudentQuizListItemDTO> quizzes = new ArrayList<>();

    public StudentQuizzesResponseDTO() {}

    public StudentQuizzesResponseDTO(Long studentId, List<StudentQuizListItemDTO> quizzes) {
        this.studentId = studentId;
        this.quizzes = quizzes;
    }

    public Long getStudentId() { return studentId; }
    public void setStudentId(Long studentId) { this.studentId = studentId; }
    public List<StudentQuizListItemDTO> getQuizzes() { return quizzes; }
    public void setQuizzes(List<StudentQuizListItemDTO> quizzes) { this.quizzes = quizzes; }
}
