package edu.retech.model.dto;

import edu.retech.enums.RepairStatus;

public class UpdateRepairStatusDTO {

    private int repairId;
    private RepairStatus previousStatus;
    private RepairStatus newStatus;
    private int changedBy;
    private String remarks;

    public UpdateRepairStatusDTO() {
    }

    public UpdateRepairStatusDTO(int repairId, RepairStatus previousStatus, RepairStatus newStatus, int changedBy,
                                 String remarks) {
        this.repairId = repairId;
        this.previousStatus = previousStatus;
        this.newStatus = newStatus;
        this.changedBy = changedBy;
        this.remarks = remarks;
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

    public String getRemarks() {
        return remarks;
    }

    public void setRemarks(String remarks) {
        this.remarks = remarks;
    }
}
