package com.springboottransition.farmdregs_v2_springboot.entity;

import jakarta.persistence.*;
@Entity
@Table(name = "usershoppingcart")
public class UserShoppingCart {

    @EmbeddedId
    private UserShoppingCartId id;

    @Column(name = "quantitypurchasing", nullable = false)
    private Integer quantity;

    @Column(name = "priceperunit", nullable = false)
    private Float unitPrice;

    @Column(name = "totalcost", nullable = false)//this is an auto-generated column
    private Float totalcost;

    public UserShoppingCart() {}

    public UserShoppingCartId getId() { return id; }
    public void setId(UserShoppingCartId id) { this.id = id; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }

    public Float getUnitPrice() { return unitPrice; }
    public void setUnitPrice(Float unitPrice) { this.unitPrice = unitPrice; }

    public Float getTotalcost() { return totalcost; }
}