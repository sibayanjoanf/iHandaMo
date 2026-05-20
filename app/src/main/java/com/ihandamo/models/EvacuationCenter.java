package com.ihandamo.models;

public class EvacuationCenter {
    private int id;
    private String centerName;
    private String barangay;
    private String district;
    private String address;
    private int capacity;
    private String contactNumber;
    private String notes;

    public EvacuationCenter() {}

    public EvacuationCenter(String centerName, String barangay, String district,
                            String address, int capacity, String contactNumber, String notes) {
        this.centerName = centerName;
        this.barangay = barangay;
        this.district = district;
        this.address = address;
        this.capacity = capacity;
        this.contactNumber = contactNumber;
        this.notes = notes;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getCenterName() { return centerName; }
    public void setCenterName(String centerName) { this.centerName = centerName; }

    public String getBarangay() { return barangay; }
    public void setBarangay(String barangay) { this.barangay = barangay; }

    public String getDistrict() { return district; }
    public void setDistrict(String district) { this.district = district; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}