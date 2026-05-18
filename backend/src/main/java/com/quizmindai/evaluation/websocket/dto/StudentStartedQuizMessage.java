package com.quizmindai.evaluation.websocket.dto;

import java.time.LocalDateTime;

public class StudentStartedQuizMessage {

    private String event = "studentStartedQuiz";
    private Long quizId;
    private String studentName;
    private LocalDateTime startedAt;

    public StudentStartedQuizMessage() {}

    public StudentStartedQuizMessage(Long quizId, String studentName, LocalDateTime startedAt) {
        this.quizId = quizId;
        this.studentName = studentName;
        this.startedAt = startedAt;
    }

    public String getEvent() { return event; }
    public void setEvent(String event) { this.event = event; }
    public Long getQuizId() { return quizId; }
    public void setQuizId(Long quizId) { this.quizId = quizId; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public LocalDateTime getStartedAt() { return startedAt; }
    public void setStartedAt(LocalDateTime startedAt) { this.startedAt = startedAt; }
}
