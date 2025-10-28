package com.example.dash.model;

public class DonationRecord {
    private String date;
    private String location;
    private String volume;

    public DonationRecord(String date, String location, String volume) {
        this.date = date;
        this.location = location;
        this.volume = volume;
    }

    public String getDate() { return date; }
    public String getLocation() { return location; }
    public String getVolume() { return volume; }
}

