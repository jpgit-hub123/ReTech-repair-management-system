package edu.retech.model;

import edu.retech.enums.RepairPriority;
import edu.retech.enums.RepairStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Repair {

    private int repairId;
    private int customerId;
    private String customerName;
    private Integer technicianId;
    private String technicianName;
    private String deviceType;
    private String brand;
    private String model;
    private String serialNumber;
    private String reportedIssue;
    private String diagnosis;
    private RepairStatus repairStatus;
    private LocalDateTime receivedDate;
    private LocalDateTime completedDate;
    private String accessories;
    private LocalDate expectedCompletionDate;
    private RepairPriority priority;
    private String customerPhone;
    private String customerEmail;
    private String customerAddress;

    public Repair() {
    }

    public Repair(int customerId, Integer technicianId, String deviceType, String brand, String model,
                  String serialNumber, String reportedIssue, String diagnosis, String accessories,
                  LocalDate expectedCompletionDate, RepairPriority priority) {
        this.customerId = customerId;
        this.technicianId = technicianId;
        this.deviceType = deviceType;
        this.brand = brand;
        this.model = model;
        this.serialNumber = serialNumber;
        this.reportedIssue = reportedIssue;
        this.diagnosis = diagnosis;
        this.accessories = accessories;
        this.expectedCompletionDate = expectedCompletionDate;
        this.priority = priority;
    }

    public Repair(int repairId, String customerName, String deviceType, String model, String technicianName,
                  LocalDateTime receivedDate, LocalDate expectedCompletionDate, RepairStatus repairStatus) {
        this.repairId = repairId;
        this.customerName = customerName;
        this.deviceType = deviceType;
        this.model = model;
        this.technicianName = technicianName;
        this.receivedDate = receivedDate;
        this.expectedCompletionDate = expectedCompletionDate;
        this.repairStatus = repairStatus;
    }

    public Repair(int repairId, int customerId, String customerName, Integer technicianId, String technicianName,
                  String deviceType, String brand, String model, String serialNumber, String reportedIssue,
                  String diagnosis, RepairStatus repairStatus, LocalDateTime receivedDate, LocalDateTime completedDate,
                  String accessories, LocalDate expectedCompletionDate, RepairPriority priority) {
        this.repairId = repairId;
        this.customerId = customerId;
        this.customerName = customerName;
        this.technicianId = technicianId;
        this.technicianName = technicianName;
        this.deviceType = deviceType;
        this.brand = brand;
        this.model = model;
        this.serialNumber = serialNumber;
        this.reportedIssue = reportedIssue;
        this.diagnosis = diagnosis;
        this.repairStatus = repairStatus;
        this.receivedDate = receivedDate;
        this.completedDate = completedDate;
        this.accessories = accessories;
        this.expectedCompletionDate = expectedCompletionDate;
        this.priority = priority;
    }

    public Repair(int repairId, String deviceType, String brand, String model, String serialNumber, String reportedIssue,
                  String diagnosis, RepairStatus repairStatus, LocalDateTime receivedDate, LocalDate expectedCompletionDate,
                  String accessories, RepairPriority priority, String customerName, String customerPhone,
                  String customerEmail, String customerAddress, String technicianName, Integer technicianId) {
        this.repairId = repairId;
        this.deviceType = deviceType;
        this.brand = brand;
        this.model = model;
        this.serialNumber = serialNumber;
        this.reportedIssue = reportedIssue;
        this.diagnosis = diagnosis;
        this.repairStatus = repairStatus;
        this.receivedDate = receivedDate;
        this.expectedCompletionDate = expectedCompletionDate;
        this.accessories = accessories;
        this.priority = priority;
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

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public Integer getTechnicianId() {
        return technicianId;
    }

    public void setTechnicianId(Integer technicianId) {
        this.technicianId = technicianId;
    }

    public String getTechnicianName() {
        return technicianName;
    }

    public void setTechnicianName(String technicianName) {
        this.technicianName = technicianName;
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

    public LocalDateTime getCompletedDate() {
        return completedDate;
    }

    public void setCompletedDate(LocalDateTime completedDate) {
        this.completedDate = completedDate;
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
}
