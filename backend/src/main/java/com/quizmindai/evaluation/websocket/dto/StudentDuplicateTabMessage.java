package com.quizmindai.evaluation.websocket.dto;

public class StudentDuplicateTabMessage {

    private String event = "studentDuplicateTab";
    private Long quizId;
    private String studentName;
    private Long tentativeId;

    public StudentDuplicateTabMessage() {}

    public StudentDuplicateTabMessage(Long quizId, String studentName, Long tentativeId) {
        this.quizId = quizId;
        this.studentName = studentName;
        this.tentativeId = tentativeId;
    }

    public String getEvent() { return event; }
    public void setEvent(String event) { this.event = event; }
    public Long getQuizId() { return quizId; }
    public void setQuizId(Long quizId) { this.quizId = quizId; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public Long getTentativeId() { return tentativeId; }
    public void setTentativeId(Long tentativeId) { this.tentativeId = tentativeId; }
}
