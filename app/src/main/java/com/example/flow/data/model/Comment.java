package com.example.flow.data.model;

import com.google.firebase.Timestamp;

public class Comment {
    private String id;
    private String userId;
    private String text;
    private Timestamp createdAt;

    public Comment() {}
    public Comment(String id, String userId, String text, Timestamp createdAt) {
        this.id = id; this.userId = userId; this.text = text; this.createdAt = createdAt;
    }
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text; }
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
}
