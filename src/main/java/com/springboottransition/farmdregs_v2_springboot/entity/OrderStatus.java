package com.springboottransition.farmdregs_v2_springboot.entity;

public enum OrderStatus {
    placed, accepted, rejected, cancelled, delivered
}//placed => initial order placement - still seller not accepted
//accepted => seller accepted the order - after placed
//rejected => seller rejected the order - after placed
//cancelled => buyer cancelled the order - after accepted
//delivered => order delivered to the buyer - after accepted
