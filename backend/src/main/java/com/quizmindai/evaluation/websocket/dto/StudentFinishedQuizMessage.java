package com.quizmindai.evaluation.websocket.dto;

import java.time.LocalDateTime;

public class StudentFinishedQuizMessage {

    private String event = "studentFinishedQuiz";
    private Long quizId;
    private Long tentativeId;
    private String studentName;
    private LocalDateTime finishedAt;
    private Integer score;
    private Integer totalPoints;

    public StudentFinishedQuizMessage() {}

    public StudentFinishedQuizMessage(Long quizId, Long tentativeId, String studentName,
                                      LocalDateTime finishedAt, Integer score, Integer totalPoints) {
        this.quizId = quizId;
        this.tentativeId = tentativeId;
        this.studentName = studentName;
        this.finishedAt = finishedAt;
        this.score = score;
        this.totalPoints = totalPoints;
    }

    public String getEvent() { return event; }
    public void setEvent(String event) { this.event = event; }
    public Long getQuizId() { return quizId; }
    public void setQuizId(Long quizId) { this.quizId = quizId; }
    public Long getTentativeId() { return tentativeId; }
    public void setTentativeId(Long tentativeId) { this.tentativeId = tentativeId; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public LocalDateTime getFinishedAt() { return finishedAt; }
    public void setFinishedAt(LocalDateTime finishedAt) { this.finishedAt = finishedAt; }
    public Integer getScore() { return score; }
    public void setScore(Integer score) { this.score = score; }
    public Integer getTotalPoints() { return totalPoints; }
    public void setTotalPoints(Integer totalPoints) { this.totalPoints = totalPoints; }
}
