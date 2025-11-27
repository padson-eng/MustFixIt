package com.example.mustfix_it;

public class Report {
    private final int id;
    private final String category;
    private final String location;
    private final String description;
    private final String photoUrl;
    private final String status;
    private final String timestamp;
    private final String username; // NEW FIELD

    // Updated constructor to accept a username
    public Report(int id, String category, String location, String description, String photoUrl, String status, String timestamp, String username) {
        this.id = id;
        this.category = category;
        this.location = location;
        this.description = description;
        this.photoUrl = photoUrl;
        this.status = status;
        this.timestamp = timestamp;
        this.username = username; // NEW ASSIGNMENT
    }

    // Getter methods for all fields
    public int getId() { return id; }
    public String getCategory() { return category; }
    public String getLocation() { return location; }
    public String getDescription() { return description; }
    public String getPhotoUrl() { return photoUrl; }
    public String getStatus() { return status; }
    public String getTimestamp() { return timestamp; }
    public String getUsername() { return username; } // NEW GETTER
}