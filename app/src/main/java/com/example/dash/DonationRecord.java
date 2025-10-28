package com.example.dash;

public class DonationRecord {
    private String donorName;
    private String location;
    private String quantity;
    private String date;

    public DonationRecord(String date, String location, String quantity) {
        this.date = date;
        this.location = location;
        this.quantity = quantity;
    }

    public String getDate() {
        return date;
    }

    public String getLocation() {
        return location;
    }

    public String getQuantity() {
        return quantity;
    }

    @Override
    public String toString() {
        return date + " - " + location + " - " + quantity;
    }
}
