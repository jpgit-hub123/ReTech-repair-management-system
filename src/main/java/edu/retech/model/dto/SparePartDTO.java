package edu.retech.model.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class SparePartDTO {

    private int partId;
    private String partName;
    private String category;
    private String brand;
    private BigDecimal unitPrice;
    private Integer quantity;
    private Integer reorderLevel;
    private String description;
    private LocalDateTime createdAt;

    public SparePartDTO() {
    }

    public SparePartDTO(String partName, String category, String brand, BigDecimal unitPrice, Integer quantity,
                        Integer reorderLevel, String description) {
        this.partName = partName;
        this.category = category;
        this.brand = brand;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.reorderLevel = reorderLevel;
        this.description = description;
    }

    public SparePartDTO(int partId, String partName, String category, String brand, BigDecimal unitPrice, Integer quantity,
                        Integer reorderLevel, String description, LocalDateTime createdAt) {
        this.partId = partId;
        this.partName = partName;
        this.category = category;
        this.brand = brand;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.reorderLevel = reorderLevel;
        this.description = description;
        this.createdAt = createdAt;
    }

    public int getPartId() {
        return partId;
    }

    public String getPartName() {
        return partName;
    }

    public void setPartName(String partName) {
        this.partName = partName;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Integer getReorderLevel() {
        return reorderLevel;
    }

    public void setReorderLevel(Integer reorderLevel) {
        this.reorderLevel = reorderLevel;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
