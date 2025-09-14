package com.example.flow.data.model;

import com.google.firebase.Timestamp;

public class Request {
    private String id;         // Firestore doc id
    private String userId;     // автор
    private String type;       // Отпуск/Документы/...
    private String status;     // В обработке/Одобрено/Отклонено/...
    private String subtitle;   // кратко (диапазон дат и т.п.)
    private String body;       // полное содержание
    private Timestamp createdAt; // серверное время
    private boolean archived;  // в архиве?

    public Request() {}

    public Request(String id, String userId, String type, String status, String subtitle,
                   String body, Timestamp createdAt, boolean archived) {
        this.id = id; this.userId = userId; this.type = type; this.status = status;
        this.subtitle = subtitle; this.body = body; this.createdAt = createdAt; this.archived = archived;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getSubtitle() { return subtitle; }
    public void setSubtitle(String subtitle) { this.subtitle = subtitle; }

    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public boolean isArchived() { return archived; }
    public void setArchived(boolean archived) { this.archived = archived; }
}
