package com.example.dash.model;

public class ApprovalRequest {
    private int id;
    private String patientName;
    private String bloodType;
    private int quantity;
    private String priorityStatus;
    private String processStatus;
    private String approvalStatus;
    private String approvalNote;
    private String createdDate;

    public ApprovalRequest() {}

    public ApprovalRequest(int id, String patientName, String bloodType, int quantity,
                           String priorityStatus, String processStatus,
                           String approvalStatus, String approvalNote, String createdDate) {
        this.id = id;
        this.patientName = patientName;
        this.bloodType = bloodType;
        this.quantity = quantity;
        this.priorityStatus = priorityStatus;
        this.processStatus = processStatus;
        this.approvalStatus = approvalStatus;
        this.approvalNote = approvalNote;
        this.createdDate = createdDate;
    }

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

    public String getApprovalStatus() { return approvalStatus; }
    public void setApprovalStatus(String approvalStatus) { this.approvalStatus = approvalStatus; }

    public String getApprovalNote() { return approvalNote; }
    public void setApprovalNote(String approvalNote) { this.approvalNote = approvalNote; }

    public String getCreatedDate() { return createdDate; }
    public void setCreatedDate(String createdDate) { this.createdDate = createdDate; }
}