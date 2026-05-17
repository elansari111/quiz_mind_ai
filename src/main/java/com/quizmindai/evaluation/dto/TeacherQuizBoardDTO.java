package com.quizmindai.evaluation.dto;

import java.util.ArrayList;
import java.util.List;

public class TeacherQuizBoardDTO {

    private Long profId;
    private List<TeacherQuizWithStudentsDTO> quizzes = new ArrayList<>();

    public TeacherQuizBoardDTO() {}

    public TeacherQuizBoardDTO(Long profId, List<TeacherQuizWithStudentsDTO> quizzes) {
        this.profId = profId;
        this.quizzes = quizzes;
    }

    public Long getProfId() { return profId; }
    public void setProfId(Long profId) { this.profId = profId; }
    public List<TeacherQuizWithStudentsDTO> getQuizzes() { return quizzes; }
    public void setQuizzes(List<TeacherQuizWithStudentsDTO> quizzes) { this.quizzes = quizzes; }
}
