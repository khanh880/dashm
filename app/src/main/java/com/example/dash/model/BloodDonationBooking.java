package com.example.dash.model;

public class BloodDonationBooking {
    private int id;
    private String donorName;
    private String phoneNumber;
    private String email;
    private String bloodType;
    private String donationDate;
    private String donationTime;
    private String location;
    private String notes;
    private String status;  // Đã đặt, Đã xác nhận, Đã hoàn thành, Đã hủy
    private String createdDate;

    public BloodDonationBooking() {}

    public BloodDonationBooking(int id, String donorName, String phoneNumber, String email,
                                String bloodType, String donationDate, String donationTime,
                                String location, String notes, String status, String createdDate) {
        this.id = id;
        this.donorName = donorName;
        this.phoneNumber = phoneNumber;
        this.email = email;
        this.bloodType = bloodType;
        this.donationDate = donationDate;
        this.donationTime = donationTime;
        this.location = location;
        this.notes = notes;
        this.status = status;
        this.createdDate = createdDate;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getDonorName() { return donorName; }
    public void setDonorName(String donorName) { this.donorName = donorName; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getBloodType() { return bloodType; }
    public void setBloodType(String bloodType) { this.bloodType = bloodType; }

    public String getDonationDate() { return donationDate; }
    public void setDonationDate(String donationDate) { this.donationDate = donationDate; }

    public String getDonationTime() { return donationTime; }
    public void setDonationTime(String donationTime) { this.donationTime = donationTime; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getCreatedDate() { return createdDate; }
    public void setCreatedDate(String createdDate) { this.createdDate = createdDate; }
}