package com.example.dash;

public class BloodRequest {
    private int id;
    private String patientName;
    private String bloodType;
    private int quantity;
    private String priorityStatus;  // Bình thường, Khẩn cấp, Cực kỳ khẩn cấp
    private String processStatus;   // Đang chờ, Đang xử lý, Hoàn thành...
    private String createdDate;

    public BloodRequest() {}

    public BloodRequest(int id, String patientName, String bloodType, int quantity,
                        String priorityStatus, String processStatus, String createdDate) {
        this.id = id;
        this.patientName = patientName;
        this.bloodType = bloodType;
        this.quantity = quantity;
        this.priorityStatus = priorityStatus;
        this.processStatus = processStatus;
        this.createdDate = createdDate;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public String getBloodType() { return bloodType; }
    public void setBloodType(String bloodType) { this.bloodType = bloodType; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public String getPriorityStatus() { return priorityStatus; }
    public void setPriorityStatus(String priorityStatus) { this.priorityStatus = priorityStatus; }

    public String getProcessStatus() { return processStatus; }
    public void setProcessStatus(String processStatus) { this.processStatus = processStatus; }

    public String getCreatedDate() { return createdDate; }
    public void setCreatedDate(String createdDate) { this.createdDate = createdDate; }
}
