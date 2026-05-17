package com.quizmindai.evaluation.dto;

public class StartQuizResponseDTO {

    private Long tentativeId;
    private String tabSessionId;

    public StartQuizResponseDTO() {}

    public StartQuizResponseDTO(Long tentativeId, String tabSessionId) {
        this.tentativeId = tentativeId;
        this.tabSessionId = tabSessionId;
    }

    public Long getTentativeId() { return tentativeId; }
    public void setTentativeId(Long tentativeId) { this.tentativeId = tentativeId; }
    public String getTabSessionId() { return tabSessionId; }
    public void setTabSessionId(String tabSessionId) { this.tabSessionId = tabSessionId; }
}
