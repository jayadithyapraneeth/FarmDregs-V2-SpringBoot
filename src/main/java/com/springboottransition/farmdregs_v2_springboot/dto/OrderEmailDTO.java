package com.springboottransition.farmdregs_v2_springboot.dto;

public class OrderEmailDTO {

    private String cropId;
    private String sellerId;
    private Integer quantity;
    private Float unitPrice;
    private String buyerId;
    private String orderId;

    public String getCropId() {
        return cropId;
    }
    public void setCropId(String cropId) { this.cropId = cropId; }

    public String getSellerId() { return sellerId; }
    public void setSellerId(String sellerId) { this.sellerId = sellerId; }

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

    public String getBuyerId() {return buyerId;}
    public void setBuyerId(String buyerId) { this.buyerId = buyerId; }

    public String getOrderId() {return orderId;}
    public void setOrderId(String generatedOrderId) { this.orderId = generatedOrderId; }

}
