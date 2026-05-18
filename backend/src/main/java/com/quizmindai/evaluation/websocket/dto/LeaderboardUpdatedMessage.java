package com.quizmindai.evaluation.websocket.dto;

import com.quizmindai.evaluation.dto.QuizLeaderboardEntryDTO;
import com.quizmindai.evaluation.websocket.QuizWebSocketEventType;

import java.util.List;

public class LeaderboardUpdatedMessage {

    private String event = QuizWebSocketEventType.LEADERBOARD_UPDATED;
    private Long quizId;
    private List<QuizLeaderboardEntryDTO> leaderboard;

    public LeaderboardUpdatedMessage() {}

    public LeaderboardUpdatedMessage(Long quizId, List<QuizLeaderboardEntryDTO> leaderboard) {
        this.quizId = quizId;
        this.leaderboard = leaderboard;
    }

    public String getEvent() { return event; }
    public void setEvent(String event) { this.event = event; }
    public Long getQuizId() { return quizId; }
    public void setQuizId(Long quizId) { this.quizId = quizId; }
    public List<QuizLeaderboardEntryDTO> getLeaderboard() { return leaderboard; }
    public void setLeaderboard(List<QuizLeaderboardEntryDTO> leaderboard) { this.leaderboard = leaderboard; }
}
