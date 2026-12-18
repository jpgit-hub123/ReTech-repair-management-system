package edu.retech.model.dto;

import java.math.BigDecimal;

public class InvoicePartDTO {

    private final String partName;
    private final int quantity;
    private final BigDecimal unitPrice;
    private final BigDecimal lineTotal;

    public InvoicePartDTO(String partName, int quantity, BigDecimal unitPrice, BigDecimal lineTotal) {
        this.partName = partName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.lineTotal = lineTotal;
    }

    public String getPartName() {
        return partName;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public BigDecimal getLineTotal() {
        return lineTotal;
    }
}
