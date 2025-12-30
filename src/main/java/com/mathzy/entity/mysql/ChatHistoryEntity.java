package com.mathzy.entity.mysql;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@MappedSuperclass
public abstract class ChatHistoryEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name="user_id")
    private Long userId;

    @Column(nullable = false, length = 1024)
    private String question;

    @Lob
    @Column(name="ai_answer")
    private String aiAnswer;

    @Column(name="source_nodes", length = 2048)
    private String sourceNodes;

    private Integer status = 1;

    @Column(name="create_time")
    private LocalDateTime createTime;

    // getter/setter
    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public String getQuestion() { return question; }
    public String getAiAnswer() { return aiAnswer; }
    public String getSourceNodes() { return sourceNodes; }
    public Integer getStatus() { return status; }
    public LocalDateTime getCreateTime() { return createTime; }

    public void setId(Long id) { this.id = id; }
    public void setUserId(Long userId) { this.userId = userId; }
    public void setQuestion(String question) { this.question = question; }
    public void setAiAnswer(String aiAnswer) { this.aiAnswer = aiAnswer; }
    public void setSourceNodes(String sourceNodes) { this.sourceNodes = sourceNodes; }
    public void setStatus(Integer status) { this.status = status; }
    public void setCreateTime(LocalDateTime createTime) { this.createTime = createTime; }
}
