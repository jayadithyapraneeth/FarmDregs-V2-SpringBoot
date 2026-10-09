package com.springboottransition.farmdregs_v2_springboot.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class BuyerCropJunctionId implements Serializable {

    @Column(name = "buyerid", length = 30, nullable = false)
    private String buyerId;

    @Column(name = "cropid", length = 30, nullable = false)
    private String cropId;

    public BuyerCropJunctionId() {}

    public BuyerCropJunctionId(String buyerId, String cropId) {
        this.buyerId = buyerId;
        this.cropId = cropId;
    }

    public String getBuyerId() { return buyerId; }
    public void setBuyerId(String buyerId) { this.buyerId = buyerId; }

    public String getCropId() { return cropId; }
    public void setCropId(String cropId) { this.cropId = cropId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        BuyerCropJunctionId that = (BuyerCropJunctionId) o;
        return Objects.equals(buyerId, that.buyerId) && Objects.equals(cropId, that.cropId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(buyerId, cropId);
    }
}
