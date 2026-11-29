package edu.retech.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class RepairPart {

    private int repairPartId;
    private int repairId;
    private int sparePartId;
    private int quantity;
    private BigDecimal unitPrice;
    private LocalDateTime allocatedAt;

    public RepairPart() {
    }

    public RepairPart(int repairId, int sparePartId, int quantity, BigDecimal unitPrice) {
        this.repairId = repairId;
        this.sparePartId = sparePartId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }

    public RepairPart(int repairPartId, int repairId, int sparePartId, int quantity, BigDecimal unitPrice, LocalDateTime allocatedAt) {
        this.repairPartId = repairPartId;
        this.repairId = repairId;
        this.sparePartId = sparePartId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.allocatedAt = allocatedAt;
    }

    public int getRepairPartId() {
        return repairPartId;
    }

    public void setRepairPartId(int repairPartId) {
        this.repairPartId = repairPartId;
    }

    public int getRepairId() {
        return repairId;
    }

    public void setRepairId(int repairId) {
        this.repairId = repairId;
    }

    public int getSparePartId() {
        return sparePartId;
    }

    public void setSparePartId(int sparePartId) {
        this.sparePartId = sparePartId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public LocalDateTime getAllocatedAt() {
        return allocatedAt;
    }

    public void setAllocatedAt(LocalDateTime allocatedAt) {
        this.allocatedAt = allocatedAt;
    }
}