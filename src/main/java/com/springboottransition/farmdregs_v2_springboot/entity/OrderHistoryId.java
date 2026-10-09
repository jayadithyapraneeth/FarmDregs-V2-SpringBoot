package com.springboottransition.farmdregs_v2_springboot.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class OrderHistoryId implements Serializable {

    @Column(name = "orderid", length = 60, nullable = false)
    private String orderId;

    @Column(name = "sellerid", length = 30, nullable = false)
    private String sellerId;

    @Column(name = "cropid", length = 40, nullable = false)
    private String cropId;

    public OrderHistoryId() {}

    public OrderHistoryId(String orderId, String sellerId, String cropId) {
        this.orderId = orderId;
        this.sellerId = sellerId;
        this.cropId = cropId;
    }

    public String getOrderId() {
        return orderId;
    }
    public void setOrderId(String orderId) {
        this.orderId = orderId;
    }

    public String getSellerId() {
        return sellerId;
    }
    public void setSellerId(String sellerId) {
        this.sellerId = sellerId;
    }

    public String getCropId() {
        return cropId;
    }
    public void setCropId(String cropId) {
        this.cropId = cropId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;

        if (o == null || getClass() != o.getClass()) return false;

        OrderHistoryId that = (OrderHistoryId) o;

        return Objects.equals(orderId, that.orderId) && Objects.equals(sellerId, that.sellerId) && Objects.equals(cropId, that.cropId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(orderId, sellerId, cropId);
    }
}
