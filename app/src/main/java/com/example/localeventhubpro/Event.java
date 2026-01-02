package com.example.localeventhubpro;

import java.util.Date;

public class Event {

    private String id;
    private String title;
    private String description;
    private String date;
    private String time;
    private String location;
    private String district;
    private String organizerId;
    private String price;
    private String imageUrl;
    private boolean isFavorite;
    private boolean isApproved;
    private boolean isRejected;
    private Date createdAt;
    private Date approvedAt;
    private Date rejectedAt;

    public Event() {
        // Firestore requires a no-arg constructor
    }

    public Event(String title, String date, String time, String location, String district, String price, String imageUrl) {
        this.title = title;
        this.date = date;
        this.time = time;
        this.location = location;
        this.district = district;
        this.price = price;
        this.imageUrl = imageUrl;
        this.isFavorite = false;
    }

    public Event(String id, String title, String description, String date, String location, String district, String organizerId, boolean isApproved, boolean isRejected) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.date = date;
        this.location = location;
        this.district = district;
        this.organizerId = organizerId;
        this.isApproved = isApproved;
        this.isRejected = isRejected;
    }

    // Getters and Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }
    public String getOrganizerId() { return organizerId; }
    public void setOrganizerId(String organizerId) { this.organizerId = organizerId; }
    public String getPrice() { return price; }
    public void setPrice(String price) { this.price = price; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public boolean isFavorite() { return isFavorite; }
    public void setFavorite(boolean favorite) { this.isFavorite = favorite; }
    public boolean isApproved() { return isApproved; }
    public void setApproved(boolean approved) { this.isApproved = approved; }
    public boolean isRejected() { return isRejected; }
    public void setRejected(boolean rejected) { this.isRejected = rejected; }
    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
    public Date getApprovedAt() { return approvedAt; }
    public void setApprovedAt(Date approvedAt) { this.approvedAt = approvedAt; }
    public Date getRejectedAt() { return rejectedAt; }
    public void setRejectedAt(Date rejectedAt) { this.rejectedAt = rejectedAt; }
}
