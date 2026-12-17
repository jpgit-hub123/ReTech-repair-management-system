package edu.retech.model.dto;

import edu.retech.enums.PaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PaymentDTO {

    private int paymentId;
    private int invoiceId;
    private String customerName;
    private PaymentMethod paymentMethod;
    private BigDecimal amountPaid;
    private LocalDateTime paymentDate;
    private int receivedBy;
    private String receivedByName;

    public PaymentDTO() {
    }

    public PaymentDTO(int paymentId, int invoiceId, String customerName, PaymentMethod paymentMethod,
                      BigDecimal amountPaid, LocalDateTime paymentDate, int receivedBy, String receivedByName) {
        this.paymentId = paymentId;
        this.invoiceId = invoiceId;
        this.customerName = customerName;
        this.paymentMethod = paymentMethod;
        this.amountPaid = amountPaid;
        this.paymentDate = paymentDate;
        this.receivedBy = receivedBy;
        this.receivedByName = receivedByName;
    }

    public int getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(int paymentId) {
        this.paymentId = paymentId;
    }

    public int getInvoiceId() {
        return invoiceId;
    }

    public void setInvoiceId(int invoiceId) {
        this.invoiceId = invoiceId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(PaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public BigDecimal getAmountPaid() {
        return amountPaid;
    }

    public void setAmountPaid(BigDecimal amountPaid) {
        this.amountPaid = amountPaid;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(LocalDateTime paymentDate) {
        this.paymentDate = paymentDate;
    }

    public int getReceivedBy() {
        return receivedBy;
    }

    public void setReceivedBy(int receivedBy) {
        this.receivedBy = receivedBy;
    }

    public String getReceivedByName() {
        return receivedByName;
    }

    public void setReceivedByName(String receivedByName) {
        this.receivedByName = receivedByName;
    }
}
