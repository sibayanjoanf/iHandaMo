package com.ihandamo.models;

public class Hotline {
    private int id;
    private String category;
    private String stationName;
    private String description;
    private String contactNumber;
    private boolean isDefault;

    public Hotline() {}

    public Hotline(String category, String stationName, String description,
                   String contactNumber, boolean isDefault) {
        this.category = category;
        this.stationName = stationName;
        this.description = description;
        this.contactNumber = contactNumber;
        this.isDefault = isDefault;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getStationName() { return stationName; }
    public void setStationName(String stationName) { this.stationName = stationName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }

    public boolean isDefault() { return isDefault; }
    public void setDefault(boolean aDefault) { isDefault = aDefault; }
}