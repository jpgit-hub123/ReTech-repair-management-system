package edu.retech.model.dto;

import edu.retech.enums.RepairPriority;
import edu.retech.enums.RepairStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class RepairDetailsDTO {

    private int repairId;
    private String deviceType;
    private String brand;
    private String model;
    private String serialNumber;
    private String reportedIssue;
    private String diagnosis;
    private RepairStatus repairStatus;
    private LocalDateTime receivedDate;
    private LocalDate expectedCompletionDate;
    private String accessories;
    private RepairPriority repairPriority;
    private String customerName;
    private String customerPhone;
    private String customerEmail;
    private String customerAddress;
    private String technicianName;
    private Integer technicianId;

    public RepairDetailsDTO(){
    }

    public RepairDetailsDTO(int repairId, String deviceType, String brand, RepairPriority repairPriority, String model,
                            String serialNumber, String reportedIssue, String diagnosis, RepairStatus repairStatus,
                            LocalDateTime receivedDate, LocalDate expectedCompletionDate, String accessories,
                            String customerName, String customerPhone, String customerEmail, String customerAddress,
                            String technicianName, Integer technicianId) {
        this.repairId = repairId;
        this.deviceType = deviceType;
        this.brand = brand;
        this.repairPriority = repairPriority;
        this.model = model;
        this.serialNumber = serialNumber;
        this.reportedIssue = reportedIssue;
        this.diagnosis = diagnosis;
        this.repairStatus = repairStatus;
        this.receivedDate = receivedDate;
        this.expectedCompletionDate = expectedCompletionDate;
        this.accessories = accessories;
        this.customerName = customerName;
        this.customerPhone = customerPhone;
        this.customerEmail = customerEmail;
        this.customerAddress = customerAddress;
        this.technicianName = technicianName;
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

    public RepairStatus getRepairStatus() {
        return repairStatus;
    }

    public void setRepairStatus(RepairStatus repairStatus) {
        this.repairStatus = repairStatus;
    }

    public LocalDateTime getReceivedDate() {
        return receivedDate;
    }

    public void setReceivedDate(LocalDateTime receivedDate) {
        this.receivedDate = receivedDate;
    }

    public LocalDate getExpectedCompletionDate() {
        return expectedCompletionDate;
    }

    public void setExpectedCompletionDate(LocalDate expectedCompletionDate) {
        this.expectedCompletionDate = expectedCompletionDate;
    }

    public String getAccessories() {
        return accessories;
    }

    public void setAccessories(String accessories) {
        this.accessories = accessories;
    }

    public RepairPriority getRepairPriority() {
        return repairPriority;
    }

    public void setRepairPriority(RepairPriority repairPriority) {
        this.repairPriority = repairPriority;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getCustomerPhone() {
        return customerPhone;
    }

    public void setCustomerPhone(String customerPhone) {
        this.customerPhone = customerPhone;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public String getCustomerAddress() {
        return customerAddress;
    }

    public void setCustomerAddress(String customerAddress) {
        this.customerAddress = customerAddress;
    }

    public String getTechnicianName() {
        return technicianName;
    }

    public void setTechnicianName(String technicianName) {
        this.technicianName = technicianName;
    }

    public Integer getTechnicianId() {
        return technicianId;
    }
}
