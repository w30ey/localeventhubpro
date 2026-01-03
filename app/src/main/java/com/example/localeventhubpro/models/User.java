package com.example.localeventhubpro.models;

import java.util.Date;

public class User {
    private String id;
    private String username;
    private String email;
    private String role; // "user", "organizer", "admin"
    private String district;
    private Date createdAt;
    
    // Firestore requires empty constructor
    public User() {}
    
    public User(String id, String username, String email, String role, String district, Date createdAt) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.role = role;
        this.district = district;
        this.createdAt = createdAt;
    }
    
    // Getters and setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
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
    
    public boolean isAdmin() { return "admin".equals(role); }
    public boolean isOrganizer() { return "organizer".equals(role); }
    public boolean isUser() { return "user".equals(role); }
}