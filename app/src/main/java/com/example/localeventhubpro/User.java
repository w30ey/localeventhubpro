package com.example.localeventhubpro;

import java.util.Date;

public class User {
    private String uid;
    private String username;
    private String email;
    private String role;
    private String district;
    private Date createdAt;

    public User() {
        // Firestore requires a no-arg constructor
    }

    public User(String uid, String username, String email, String role, String district, Date createdAt) {
        this.uid = uid;
        this.username = username;
        this.email = email;
        this.role = role;
        this.district = district;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }
    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
}
