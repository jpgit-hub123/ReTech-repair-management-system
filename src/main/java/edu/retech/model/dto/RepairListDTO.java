package edu.retech.model.dto;

import edu.retech.enums.RepairStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class RepairListDTO {

    private int repairId;
    private String customerName;
    private String deviceType;
    private String model;
    private String technicianName;
    private LocalDateTime receivedDate;
    private LocalDate expectedCompletionDate;
    private RepairStatus repairStatus;

    public RepairListDTO() {
    }

    public RepairListDTO(int repairId, String customerName, String deviceType, String model, String technicianName,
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

    public int getRepairId() {
        return repairId;
    }

    public void setRepairId(int repairId) {
        this.repairId = repairId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getDeviceType() {
        return deviceType;
    }

    public void setDeviceType(String deviceType) {
        this.deviceType = deviceType;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public String getTechnicianName() {
        return technicianName;
    }

    public void setTechnicianName(String technicianName) {
        this.technicianName = technicianName;
    }

    public LocalDateTime getReceivedDate() {
        return receivedDate;
    }

    public void setReceivedDate(LocalDateTime receivedDate) {
        this.receivedDate = receivedDate;
    }

    public RepairStatus getRepairStatus() {
        return repairStatus;
    }

    public void setRepairStatus(RepairStatus repairStatus) {
        this.repairStatus = repairStatus;
    }

    public LocalDate getExpectedCompletionDate() {
        return expectedCompletionDate;
    }

    public void setExpectedCompletionDate(LocalDate expectedCompletionDate) {
        this.expectedCompletionDate = expectedCompletionDate;
    }
}
