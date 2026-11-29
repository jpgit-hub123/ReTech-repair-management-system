package edu.retech.model;

import edu.retech.enums.PaymentMethod;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Payment {

    private int paymentId;
    private int invoiceId;
    private PaymentMethod paymentMethod;
    private BigDecimal amountPaid;
    private LocalDateTime paymentDate;
    private int receivedBy;

    public Payment() {
    }

    public Payment(int invoiceId, PaymentMethod paymentMethod, BigDecimal amountPaid, int receivedBy) {
        this.invoiceId = invoiceId;
        this.paymentMethod = paymentMethod;
        this.amountPaid = amountPaid;
        this.receivedBy = receivedBy;
    }

    public Payment(int paymentId, int invoiceId, PaymentMethod paymentMethod, BigDecimal amountPaid,
                   LocalDateTime paymentDate, int receivedBy) {
        this.paymentId = paymentId;
        this.invoiceId = invoiceId;
        this.paymentMethod = paymentMethod;
        this.amountPaid = amountPaid;
        this.paymentDate = paymentDate;
        this.receivedBy = receivedBy;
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
}
