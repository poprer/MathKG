package com.mathzy.dto.aiquestion;

public class ChatSendRequest {
    private Long userId;
    private String question;
    public ChatSendRequest() {}

    public ChatSendRequest(Long userId, String question) {
        this.userId = userId;
        this.question = question;
    }
    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getQuestion() {
        return question;
    }

    public void setQuestion(String question) {
        this.question = question;
    }
}

