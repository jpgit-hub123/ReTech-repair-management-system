package edu.retech.model.dto;

import java.math.BigDecimal;

public class RepairPartAllocationItemDTO {

    private final SparePartDTO sparePart;
    private int requestedQuantity;
    private final BigDecimal unitPrice;

    public RepairPartAllocationItemDTO(SparePartDTO sparePart, int requestedQuantity) {
        this.sparePart = sparePart;
        this.requestedQuantity = requestedQuantity;
        this.unitPrice = sparePart.getUnitPrice();
    }

    public int getPartId() {
        return sparePart.getPartId();
    }

    public String getPartName() {
        return sparePart.getPartName();
    }

    public String getCategory() {
        return sparePart.getCategory();
    }

    public int getAvailableStock() {
        return sparePart.getQuantity() == null
                ? 0
                : sparePart.getQuantity();
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public int getRequestedQuantity() {
        return requestedQuantity;
    }

    public void setRequestedQuantity(int requestedQuantity) {
        this.requestedQuantity = requestedQuantity;
    }

    public BigDecimal getLineTotal() {
        return unitPrice.multiply(BigDecimal.valueOf(requestedQuantity));
    }
}
