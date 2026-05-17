package com.quizmindai.evaluation.config;

/**
 * Documentation des topics STOMP du module évaluation.
 * Broker configuré dans {@link com.quizmindai.websocket.WebSocketConfig} (préfixe {@code /topic}).
 */
public final class EvaluationWebSocketTopics {

    public static final String TEACHER_PREFIX = "/topic/teacher/";
    public static final String STUDENT_PREFIX = "/topic/student/";

    private EvaluationWebSocketTopics() {}
}
