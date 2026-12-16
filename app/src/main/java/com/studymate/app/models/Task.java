package com.studymate.app.models;

import java.io.Serializable;

// Represents a study task stored in Firestore
public class Task implements Serializable {

    private String id;
    private String title;
    private String description;
    private String subject;
    private String dueDate;       // human-readable e.g. "2024-12-20"
    private long   dueMillis;     // epoch ms, used for sorting
    private String priority;      // "High", "Medium", "Low"
    private boolean completed;
    private long   createdAt;

    // Required empty constructor for Firestore deserialization
    public Task() {}

    // Full constructor used when creating a new task
    public Task(String id, String title, String description, String subject,
                String dueDate, long dueMillis, String priority,
                boolean completed, long createdAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.subject = subject;
        this.dueDate = dueDate;
        this.dueMillis = dueMillis;
        this.priority = priority;
        this.completed = completed;
        this.createdAt = createdAt;
    }

    // --- Getters ---
    public String getId()          { return id; }
    public String getTitle()       { return title; }
    public String getDescription() { return description; }
    public String getSubject()     { return subject; }
    public String getDueDate()     { return dueDate; }
    public long   getDueMillis()   { return dueMillis; }
    public String getPriority()    { return priority; }
    public boolean isCompleted()   { return completed; }
    public long   getCreatedAt()   { return createdAt; }

    // --- Setters ---
    public void setId(String id)                 { this.id = id; }
    public void setTitle(String title)           { this.title = title; }
    public void setDescription(String d)         { this.description = d; }
    public void setSubject(String subject)       { this.subject = subject; }
    public void setDueDate(String dueDate)       { this.dueDate = dueDate; }
    public void setDueMillis(long dueMillis)     { this.dueMillis = dueMillis; }
    public void setPriority(String priority)     { this.priority = priority; }
    public void setCompleted(boolean completed)  { this.completed = completed; }
    public void setCreatedAt(long createdAt)     { this.createdAt = createdAt; }
}
