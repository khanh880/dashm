package com.example.dash.model;

public class BloodTypeStat {
    private String bloodType;
    private int donationCount;
    private int totalVolume;
    private float percentage;

    public BloodTypeStat() {}

    public BloodTypeStat(String bloodType, int donationCount, int totalVolume, float percentage) {
        this.bloodType = bloodType;
        this.donationCount = donationCount;
        this.totalVolume = totalVolume;
        this.percentage = percentage;
    }

    public String getBloodType() { return bloodType; }
    public void setBloodType(String bloodType) { this.bloodType = bloodType; }

    public int getDonationCount() { return donationCount; }
    public void setDonationCount(int donationCount) { this.donationCount = donationCount; }

    public int getTotalVolume() { return totalVolume; }
    public void setTotalVolume(int totalVolume) { this.totalVolume = totalVolume; }

    public float getPercentage() { return percentage; }
    public void setPercentage(float percentage) { this.percentage = percentage; }
}