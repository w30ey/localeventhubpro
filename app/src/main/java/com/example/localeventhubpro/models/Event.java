package com.example.localeventhubpro.models;

import java.util.Date;

public class Event {
    private String id;
    private String title;
    private String description;
    private Date date;
    private String time;
    private String location;
    private String district; // Bole, Arada, Yeka, Nifas Silk
    private String category; // Music, Art, Food, Sports, etc.
    private String organizerId;
    private String organizerName;
    private String imageUrl;
    private double price;
    private int capacity;
    private int attending;
    private boolean approved;
    private Date createdAt;
    private Date approvedAt;
    private Date rejectedAt;
    
    // Firestore requires empty constructor
    public Event() {}
    
    // Constructor
    public Event(String id, String title, String description, Date date, String time, 
                 String location, String district, String category, String organizerId, 
                 String organizerName, String imageUrl, double price, int capacity) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.date = date;
        this.time = time;
        this.location = location;
        this.district = district;
        this.category = category;
        this.organizerId = organizerId;
        this.organizerName = organizerName;
        this.imageUrl = imageUrl;
        this.price = price;
        this.capacity = capacity;
        this.attending = 0;
        this.approved = false;
        this.createdAt = new Date();
    }
    
    // Getters and setters for all fields
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public Date getDate() { return date; }
    public void setDate(Date date) { this.date = date; }
    
    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }
    
    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
    
    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }
    
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    
    public String getOrganizerId() { return organizerId; }
    public void setOrganizerId(String organizerId) { this.organizerId = organizerId; }
    
    public String getOrganizerName() { return organizerName; }
    public void setOrganizerName(String organizerName) { this.organizerName = organizerName; }
    
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    
    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }
    
    public int getAttending() { return attending; }
    public void setAttending(int attending) { this.attending = attending; }
    
    public boolean isApproved() { return approved; }
    public void setApproved(boolean approved) { this.approved = approved; }
    
    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
    
    public Date getApprovedAt() { return approvedAt; }
    public void setApprovedAt(Date approvedAt) { this.approvedAt = approvedAt; }
    
    public Date getRejectedAt() { return rejectedAt; }
    public void setRejectedAt(Date rejectedAt) { this.rejectedAt = rejectedAt; }
    
    // Helper methods
    public boolean isFree() { return price == 0; }
    public int getRemainingSeats() { return capacity - attending; }
    public boolean isFull() { return attending >= capacity; }
    public String getFormattedPrice() { 
        return isFree() ? "Free" : String.format("ETB %.2f", price); 
    }
}