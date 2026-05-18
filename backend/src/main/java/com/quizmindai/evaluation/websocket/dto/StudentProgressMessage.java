package com.quizmindai.evaluation.websocket.dto;

import com.quizmindai.evaluation.websocket.QuizWebSocketEventType;

public class StudentProgressMessage {

    private String event = QuizWebSocketEventType.STUDENT_PROGRESS;
    private Long quizId;
    private Long tentativeId;
    private String studentName;
    private int answeredCount;
    private int totalQuestions;

    public StudentProgressMessage() {}

    public StudentProgressMessage(Long quizId, Long tentativeId, String studentName,
                                  int answeredCount, int totalQuestions) {
        this.quizId = quizId;
        this.tentativeId = tentativeId;
        this.studentName = studentName;
        this.answeredCount = answeredCount;
        this.totalQuestions = totalQuestions;
    }

    public String getEvent() { return event; }
    public void setEvent(String event) { this.event = event; }
    public Long getQuizId() { return quizId; }
    public void setQuizId(Long quizId) { this.quizId = quizId; }
    public Long getTentativeId() { return tentativeId; }
    public void setTentativeId(Long tentativeId) { this.tentativeId = tentativeId; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public int getAnsweredCount() { return answeredCount; }
    public void setAnsweredCount(int answeredCount) { this.answeredCount = answeredCount; }
    public int getTotalQuestions() { return totalQuestions; }
    public void setTotalQuestions(int totalQuestions) { this.totalQuestions = totalQuestions; }
}
