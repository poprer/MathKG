package com.mathzy.entity.mysql;
import jakarta.persistence.*;
@Entity
@Table(name = "chat_history")
public class ChatRecord extends ChatHistoryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;
    private String question;
    private String aiAnswer;

    @Lob
    private String sourceNodes;  // To store sources as JSON

    // Getters and setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getAiAnswer() {
        return aiAnswer;
    }

    public void setAiAnswer(String aiAnswer) {
        this.aiAnswer = aiAnswer;
    }

    public String getSourceNodes() {
        return sourceNodes;
    }

    public void setSourceNodes(String sourceNodes) {
        this.sourceNodes = sourceNodes;
    }
}
