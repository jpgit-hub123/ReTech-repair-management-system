package edu.retech.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Invoice {

    private int invoiceId;
    private int repairId;
    private BigDecimal serviceCharge;
    private BigDecimal totalAmount;
    private LocalDateTime invoiceDate;

    public Invoice() {
    }

    public Invoice(int repairId, BigDecimal serviceCharge, BigDecimal totalAmount) {
        this.repairId = repairId;
        this.serviceCharge = serviceCharge;
        this.totalAmount = totalAmount;
    }

    public Invoice(int invoiceId, int repairId, BigDecimal serviceCharge, BigDecimal totalAmount, LocalDateTime invoiceDate) {
        this.invoiceId = invoiceId;
        this.repairId = repairId;
        this.serviceCharge = serviceCharge;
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

    public BigDecimal getServiceCharge() {
        return serviceCharge;
    }

    public void setServiceCharge(BigDecimal serviceCharge) {
        this.serviceCharge = serviceCharge;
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
}
