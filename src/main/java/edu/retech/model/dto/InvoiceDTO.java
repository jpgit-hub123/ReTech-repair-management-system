package edu.retech.model.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class InvoiceDTO {

    private int invoiceId;
    private int repairId;
    private String customerName;
    private String deviceType;
    private String brand;
    private String model;
    private BigDecimal partsSubTotal;
    private BigDecimal serviceCharge;
    private BigDecimal totalAmount;
    private LocalDateTime invoiceDate;
    private boolean paid;

    public InvoiceDTO() {
    }

    public InvoiceDTO(int invoiceId, int repairId, String customerName, String deviceType, String brand, String model,
                      BigDecimal partsSubTotal, BigDecimal serviceCharge, BigDecimal totalAmount,
                      LocalDateTime invoiceDate, boolean paid) {
        this.invoiceId = invoiceId;
        this.repairId = repairId;
        this.customerName = customerName;
        this.deviceType = deviceType;
        this.brand = brand;
        this.model = model;
        this.partsSubTotal = partsSubTotal;
        this.serviceCharge = serviceCharge;
        this.totalAmount = totalAmount;
        this.invoiceDate = invoiceDate;
        this.paid = paid;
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

    public BigDecimal getPartsSubTotal() {
        return partsSubTotal;
    }

    public void setPartsSubTotal(BigDecimal partsSubTotal) {
        this.partsSubTotal = partsSubTotal;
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

    public boolean isPaid() {
        return paid;
    }

    public void setPaid(boolean paid) {
        this.paid = paid;
    }
}
