package edu.retech.model.dto;

import edu.retech.enums.RepairStatus;

import java.time.LocalDateTime;

public class RepairStatusHistoryDTO {

    private RepairStatus previousStatus;
    private RepairStatus newStatus;
    private String changedUser;
    private LocalDateTime changedAt;

    public RepairStatusHistoryDTO() {
    }

    public RepairStatusHistoryDTO(RepairStatus previousStatus, RepairStatus newStatus, String changedUser,
                                  LocalDateTime changedAt) {
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
        this.changedUser = changedUser;
        this.changedAt = changedAt;
    }

    public RepairStatus getPreviousStatus() {
        return previousStatus;
    }

    public void setPreviousStatus(RepairStatus previousStatus) {
        this.previousStatus = previousStatus;
    }

    public RepairStatus getNewStatus() {
        return newStatus;
    }

    public void setNewStatus(RepairStatus newStatus) {
        this.newStatus = newStatus;
    }

    public String getChangedUser() {
        return changedUser;
    }

    public void setChangedUser(String changedUser) {
        this.changedUser = changedUser;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }

    public void setChangedAt(LocalDateTime changedAt) {
        this.changedAt = changedAt;
    }
}
