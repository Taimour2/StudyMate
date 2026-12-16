package com.studymate.app.models;

// Represents basic user data stored in Firestore users/{uid}
public class UserProfile {

    private String name;
    private String email;
    private long   createdAt;

    // Required empty constructor for Firestore deserialization
    public UserProfile() {}

    // Full constructor used on sign up
    public UserProfile(String name, String email, long createdAt) {
        this.name = name;
        this.email = email;
        this.createdAt = createdAt;
    }

    // --- Getters ---
    public String getName()      { return name; }
    public String getEmail()     { return email; }
    public long   getCreatedAt() { return createdAt; }

    // --- Setters ---
    public void setName(String name)         { this.name = name; }
    public void setEmail(String email)       { this.email = email; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
