package com.quizmindai.evaluation.websocket;

public final class QuizWebSocketEventType {

    public static final String STUDENT_STARTED_QUIZ = "studentStartedQuiz";
    public static final String STUDENT_FINISHED_QUIZ = "studentFinishedQuiz";
    public static final String NEW_QUIZ_AVAILABLE = "newQuizAvailable";
    public static final String STUDENT_PROGRESS = "studentProgress";
    public static final String LEADERBOARD_UPDATED = "leaderboardUpdated";

    private QuizWebSocketEventType() {}
}
