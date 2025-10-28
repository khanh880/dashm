package com.example.dash.model;

public class DonationApproval {
    private int id;
    private String donorName;
    private String bloodType;
    private String requestDate;
    private String status;

    public DonationApproval(int id, String donorName, String bloodType, String requestDate, String status) {
        this.id = id;
        this.donorName = donorName;
        this.bloodType = bloodType;
        this.requestDate = requestDate;
        this.status = status;
    }

    public int getId() { return id; }
    public String getDonorName() { return donorName; }
    public String getBloodType() { return bloodType; }
    public String getRequestDate() { return requestDate; }
    public String getStatus() { return status; }

    public void setStatus(String status) { this.status = status; }
}
