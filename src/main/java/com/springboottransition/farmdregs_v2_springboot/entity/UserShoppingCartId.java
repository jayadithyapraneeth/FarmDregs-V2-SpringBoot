package com.springboottransition.farmdregs_v2_springboot.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class UserShoppingCartId implements Serializable {
    @Column(name = "buyerid", length = 30, nullable = false)
    private String buyerId;

    @Column(name = "cropid", length = 30, nullable = false)
    private String cropId;

    @Column(name = "sellerid", length = 30, nullable = false)
    private String sellerId;

    public UserShoppingCartId() {}

    public UserShoppingCartId(String buyerId, String cropId, String sellerId) {
        this.buyerId = buyerId;
        this.cropId = cropId;
        this.sellerId = sellerId;
    }

    public String getBuyerId() { return buyerId; }
    public void setBuyerId(String buyerId) { this.buyerId = buyerId; }

    public String getCropId() { return cropId; }
    public void setCropId(String cropId) { this.cropId = cropId; }

    public String getSellerId() { return sellerId; }
    public void setSellerId(String sellerId) { this.sellerId = sellerId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass())
            return false;
        UserShoppingCartId that = (UserShoppingCartId) o;
        return Objects.equals(buyerId, that.buyerId) && Objects.equals(cropId, that.cropId) && Objects.equals(sellerId, that.sellerId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(buyerId, cropId, sellerId);
    }
}
