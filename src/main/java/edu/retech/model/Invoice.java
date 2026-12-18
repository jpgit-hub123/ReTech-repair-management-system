package edu.retech.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Invoice {

    private int invoiceId;
    private int repairId;
    private BigDecimal totalAmount;
    private LocalDateTime invoiceDate;
    private BigDecimal labourCharge;
    private BigDecimal additionalCharge;

    public Invoice() {
    }

    public Invoice(int repairId, BigDecimal labourCharge, BigDecimal additionalCharge, BigDecimal totalAmount) {
        this.repairId = repairId;
        this.labourCharge = labourCharge;
        this.additionalCharge = additionalCharge;
        this.totalAmount = totalAmount;
    }

    public Invoice(int invoiceId, int repairId, BigDecimal labourCharge, BigDecimal additionalCharge,
                   BigDecimal totalAmount, LocalDateTime invoiceDate) {
        this.invoiceId = invoiceId;
        this.repairId = repairId;
        this.labourCharge = labourCharge;
        this.additionalCharge = additionalCharge;
        this.totalAmount = totalAmount;
        this.invoiceDate = invoiceDate;
    }

    public int getInvoiceId() {
        return invoiceId;
    }

    public void setInvoiceId(int invoiceId) {
        this.invoiceId = invoiceId;
    }

    public int getRepairId() {
        return repairId;
    }

    public void setRepairId(int repairId) {
        this.repairId = repairId;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public LocalDateTime getInvoiceDate() {
        return invoiceDate;
    }

    public void setInvoiceDate(LocalDateTime invoiceDate) {
        this.invoiceDate = invoiceDate;
    }

    public BigDecimal getLabourCharge() {
        return labourCharge;
    }

    public void setLabourCharge(BigDecimal labourCharge) {
        this.labourCharge = labourCharge;
    }

    public BigDecimal getAdditionalCharge() {
        return additionalCharge;
    }

    public void setAdditionalCharge(BigDecimal additionalCharge) {
        this.additionalCharge = additionalCharge;
    }
}
