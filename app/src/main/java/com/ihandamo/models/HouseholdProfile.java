package com.ihandamo.models;

public class HouseholdProfile {
    private int id;
    private String householdName;
    private String addressStreet;
    private String addressBarangay;
    private String addressMunicipality;
    private String addressProvince;
    private String headOfHousehold;
    private String contactNumber;
    private String pinHash;
    private String createdAt;

    public HouseholdProfile() {}

    public HouseholdProfile(String householdName, String addressStreet, String addressBarangay,
                            String addressMunicipality, String addressProvince,
                            String headOfHousehold, String contactNumber, String pinHash) {
        this.householdName = householdName;
        this.addressStreet = addressStreet;
        this.addressBarangay = addressBarangay;
        this.addressMunicipality = addressMunicipality;
        this.addressProvince = addressProvince;
        this.headOfHousehold = headOfHousehold;
        this.contactNumber = contactNumber;
        this.pinHash = pinHash;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getHouseholdName() { return householdName; }
    public void setHouseholdName(String householdName) { this.householdName = householdName; }

    public String getAddressStreet() { return addressStreet; }
    public void setAddressStreet(String addressStreet) { this.addressStreet = addressStreet; }

    public String getAddressBarangay() { return addressBarangay; }
    public void setAddressBarangay(String addressBarangay) { this.addressBarangay = addressBarangay; }

    public String getAddressMunicipality() { return addressMunicipality; }
    public void setAddressMunicipality(String addressMunicipality) { this.addressMunicipality = addressMunicipality; }

    public String getAddressProvince() { return addressProvince; }
    public void setAddressProvince(String addressProvince) { this.addressProvince = addressProvince; }

    public String getHeadOfHousehold() { return headOfHousehold; }
    public void setHeadOfHousehold(String headOfHousehold) { this.headOfHousehold = headOfHousehold; }

    public String getContactNumber() { return contactNumber; }
    public void setContactNumber(String contactNumber) { this.contactNumber = contactNumber; }

    public String getPinHash() { return pinHash; }
    public void setPinHash(String pinHash) { this.pinHash = pinHash; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}