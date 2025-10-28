package com.example.dash;

public class Donor {
    private int id;
    private String name;
    private String bloodGroup;
    private String donationDate;
    private String hospital;

    public Donor(int id, String name, String bloodGroup, String donationDate, String hospital) {
        this.id = id;
        this.name = name;
        this.bloodGroup = bloodGroup;
        this.donationDate = donationDate;
        this.hospital = hospital;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getBloodGroup() { return bloodGroup; }
    public String getDonationDate() { return donationDate; }
    public String getHospital() { return hospital; }
}
