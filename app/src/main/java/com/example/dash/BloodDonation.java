package com.example.dash.model;

public class BloodDonation {
    private int id;
    private String donorName;
    private String phoneNumber;
    private String email;
    private String bloodType;
    private String donationDate;
    private int donationVolume;
    private String location;

    // Getters và Setters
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

    public int getDonationVolume() { return donationVolume; }
    public void setDonationVolume(int donationVolume) { this.donationVolume = donationVolume; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }
}
