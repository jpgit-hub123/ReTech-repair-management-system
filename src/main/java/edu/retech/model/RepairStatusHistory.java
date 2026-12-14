package edu.retech.model;

import edu.retech.enums.RepairStatus;

import java.time.LocalDateTime;

public class RepairStatusHistory {

    private int historyId;
    private int repairId;
    private RepairStatus previousStatus;
    private RepairStatus newStatus;
    private int changedBy;
    private LocalDateTime changedAt;
    private String remarks;
    private String changedUser;

    public RepairStatusHistory() {
    }

    public RepairStatusHistory(int repairId, RepairStatus previousStatus, RepairStatus newStatus, int changedBy, String remarks) {
        this.repairId = repairId;
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
        this.changedBy = changedBy;
        this.remarks = remarks;
    }

    public RepairStatusHistory(RepairStatus previousStatus, RepairStatus newStatus, int changedBy, String remarks) {
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
        this.changedBy = changedBy;
        this.remarks = remarks;
    }

    public RepairStatusHistory(RepairStatus previousStatus, RepairStatus newStatus, String changedUser,
                               LocalDateTime changedAt) {
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
        this.changedUser = changedUser;
        this.changedAt = changedAt;
    }

    public RepairStatusHistory(int historyId, int repairId, RepairStatus previousStatus, RepairStatus newStatus,
                               int changedBy, LocalDateTime changedAt, String remarks) {
        this.historyId = historyId;
        this.repairId = repairId;
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
        this.changedBy = changedBy;
        this.changedAt = changedAt;
        this.remarks = remarks;
    }

    public int getHistoryId() {
        return historyId;
    }

    public void setHistoryId(int historyId) {
        this.historyId = historyId;
    }

    public int getRepairId() {
        return repairId;
    }

    public void setRepairId(int repairId) {
        this.repairId = repairId;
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

    public int getChangedBy() {
        return changedBy;
    }

    public void setChangedBy(int changedBy) {
        this.changedBy = changedBy;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }

    public void setChangedAt(LocalDateTime changedAt) {
        this.changedAt = changedAt;
    }

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }

    public String getChangedUser() {
        return changedUser;
    }

    public void setChangedUser(String changedUser) {
        this.changedUser = changedUser;
    }
}
