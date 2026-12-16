package edu.retech.model.dto;

import edu.retech.enums.RepairPriority;

import java.time.LocalDate;

public class UpdateRepairDTO {

    private int repairId;
    private String deviceType;
    private String brand;
    private String model;
    private String serialNumber;
    private String reportedIssue;
    private String diagnosis;
    private String accessories;
    private LocalDate expectedCompletionDate;
    private RepairPriority priority;
    private Integer technicianId;

    public UpdateRepairDTO() {
    }

    public UpdateRepairDTO(int repairId, String deviceType, String brand, String model, String serialNumber,
                           String reportedIssue, String diagnosis, String accessories, LocalDate expectedCompletionDate,
                           RepairPriority priority, Integer technicianId) {
        this.repairId = repairId;
        this.deviceType = deviceType;
        this.brand = brand;
        this.model = model;
        this.serialNumber = serialNumber;
        this.reportedIssue = reportedIssue;
        this.diagnosis = diagnosis;
        this.accessories = accessories;
        this.expectedCompletionDate = expectedCompletionDate;
        this.priority = priority;
        this.technicianId = technicianId;
    }

    public int getRepairId() {
        return repairId;
    }

    public void setRepairId(int repairId) {
        this.repairId = repairId;
    }

    public String getDeviceType() {
        return deviceType;
    }

    public void setDeviceType(String deviceType) {
        this.deviceType = deviceType;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getSerialNumber() {
        return serialNumber;
    }

    public void setSerialNumber(String serialNumber) {
        this.serialNumber = serialNumber;
    }

    public String getReportedIssue() {
        return reportedIssue;
    }

    public void setReportedIssue(String reportedIssue) {
        this.reportedIssue = reportedIssue;
    }

    public String getDiagnosis() {
        return diagnosis;
    }

    public void setDiagnosis(String diagnosis) {
        this.diagnosis = diagnosis;
    }

    public String getAccessories() {
        return accessories;
    }

    public void setAccessories(String accessories) {
        this.accessories = accessories;
    }

    public LocalDate getExpectedCompletionDate() {
        return expectedCompletionDate;
    }

    public void setExpectedCompletionDate(LocalDate expectedCompletionDate) {
        this.expectedCompletionDate = expectedCompletionDate;
    }

    public RepairPriority getPriority() {
        return priority;
    }

    public void setPriority(RepairPriority priority) {
        this.priority = priority;
    }

    public Integer getTechnicianId() {
        return technicianId;
    }

    public void setTechnicianId(Integer technicianId) {
        this.technicianId = technicianId;
    }
}
