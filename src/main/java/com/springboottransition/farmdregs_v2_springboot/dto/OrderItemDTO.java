package com.springboottransition.farmdregs_v2_springboot.dto;


//DTOs (Data Transfer Objects) are nothing but data structures used across the project
public class OrderItemDTO {
    private String cropId;
    private String sellerId;
    private Integer quantity;
    private Float unitPrice;

    public String getCropId() {
        return cropId;
    }
    public void setCropId(String cropId) {
        this.cropId = cropId;
    }

    public String getSellerId() {
        return sellerId;
    }
    public void setSellerId(String sellerId) {
        this.sellerId = sellerId;
    }

    public Integer getQuantity() {
        return quantity;
    }
    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Float getUnitPrice() {
        return unitPrice;
    }
    public void setUnitPrice(Float unitPrice) {
        this.unitPrice = unitPrice;
    }
}
