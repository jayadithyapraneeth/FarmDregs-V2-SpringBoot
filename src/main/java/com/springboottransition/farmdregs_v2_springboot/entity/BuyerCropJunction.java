package com.springboottransition.farmdregs_v2_springboot.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "buyercropjunction")
public class BuyerCropJunction {

    @EmbeddedId
    private BuyerCropJunctionId id;

    public BuyerCropJunction() {}

    public BuyerCropJunction(BuyerCropJunctionId id) {
        this.id = id;
    }

    public BuyerCropJunctionId getId() {
        return id;
    }
    public void setId(BuyerCropJunctionId id) {
        this.id = id;
    }
}
