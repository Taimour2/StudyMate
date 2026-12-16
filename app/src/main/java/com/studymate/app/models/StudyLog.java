package com.studymate.app.models;

// Represents one focus study session stored in Realtime Database
public class StudyLog {

    private String id;        // push key from Realtime DB
    private String subject;
    private int    minutes;
    private long   timestamp; // epoch ms when session ended

    // Required empty constructor for Firebase deserialization
    public StudyLog() {}

    // Full constructor used when saving a new session
    public StudyLog(String id, String subject, int minutes, long timestamp) {
        this.id = id;
        this.subject = subject;
        this.minutes = minutes;
        this.timestamp = timestamp;
    }

    // --- Getters ---
    public String getId()        { return id; }
    public String getSubject()   { return subject; }
    public int    getMinutes()   { return minutes; }
    public long   getTimestamp() { return timestamp; }

    // --- Setters ---
    public void setId(String id)             { this.id = id; }
    public void setSubject(String subject)   { this.subject = subject; }
    public void setMinutes(int minutes)      { this.minutes = minutes; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
