package com.ihandamo.models;

public class FamilyMember {
    private int id;
    private String name;
    private String nickname;
    private int age;
    private String gender;
    private String bloodType;
    private String medicalConditions;
    private String medications;
    private String emergencyContactName;
    private String emergencyContactNumber;
    private String photoPath;

    public FamilyMember() {}

    public FamilyMember(String name, String nickname, int age, String gender,
                        String bloodType, String medicalConditions, String medications,
                        String emergencyContactName, String emergencyContactNumber, String photoPath) {
        this.name = name;
        this.nickname = nickname;
        this.age = age;
        this.gender = gender;
        this.bloodType = bloodType;
        this.medicalConditions = medicalConditions;
        this.medications = medications;
        this.emergencyContactName = emergencyContactName;
        this.emergencyContactNumber = emergencyContactNumber;
        this.photoPath = photoPath;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }

    public int getAge() { return age; }
    public void setAge(int age) { this.age = age; }

    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }

    public String getBloodType() { return bloodType; }
    public void setBloodType(String bloodType) { this.bloodType = bloodType; }

    public String getMedicalConditions() { return medicalConditions; }
    public void setMedicalConditions(String medicalConditions) { this.medicalConditions = medicalConditions; }

    public String getMedications() { return medications; }
    public void setMedications(String medications) { this.medications = medications; }

    public String getEmergencyContactName() { return emergencyContactName; }
    public void setEmergencyContactName(String emergencyContactName) { this.emergencyContactName = emergencyContactName; }

    public String getEmergencyContactNumber() { return emergencyContactNumber; }
    public void setEmergencyContactNumber(String emergencyContactNumber) { this.emergencyContactNumber = emergencyContactNumber; }

    public String getPhotoPath() { return photoPath; }
    public void setPhotoPath(String photoPath) { this.photoPath = photoPath; }
}