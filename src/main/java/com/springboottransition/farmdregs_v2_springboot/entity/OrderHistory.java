package com.springboottransition.farmdregs_v2_springboot.entity;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "orderhistory")
public class OrderHistory {
    @EmbeddedId
    private OrderHistoryId id;

    @Column(name = "buyerid", length = 30, nullable = false)
    private String buyerId;

//    @Column(name = "sellerid", length = 30, nullable = false)
//    private String sellerId;

    @Column(name = "noofunits", nullable = false) private Integer noOfUnits;//noounitsordered
    @Column(name = "orderworth", nullable = false) private Integer orderWorth;
    @Column(name = "totalpayable", nullable = false) private Integer totalPayable;

    @Column(name = "fromaddress", columnDefinition = "TEXT", nullable = false)
    private String fromAddress;

    @Column(name = "toaddress", columnDefinition = "TEXT", nullable = false)
    private String toAddress;

    @Enumerated(EnumType.STRING)//order status
    @Column(name = "status", nullable = false)
    private OrderStatus status;//'accepted','rejected','placed','cancelled','delivered'

    @Column(name = "reason", columnDefinition = "TEXT") private String reason;//will stay null if order is not cancelled
    @Column(name = "Date", nullable = false) private LocalDateTime date;//order placement date

    @Enumerated(EnumType.STRING)
    @Column(name = "paymentstatus", nullable = false) //"paid","pending","denied"
    private PaymentStatus paymentStatus;

    @Enumerated(EnumType.STRING)
    @Column(name = "cancelledby")
    private Role cancelledby;

    @Column(name = "paymentdate") private LocalDateTime paymentDate;
    @Column(name = "delivereddate") private LocalDate deliveredDate;
    @Column(name = "unitprice") private Float unitPrice;

    public OrderHistory() {}

    public OrderHistoryId getId() { return id; }
    public void setId(OrderHistoryId id) { this.id = id; }

    public String getBuyerId() { return buyerId; }
    public void setBuyerId(String buyerId) { this.buyerId = buyerId; }

    public Integer getNoOfUnits() { return noOfUnits; }
    public void setNoOfUnits(Integer noOfUnits) { this.noOfUnits = noOfUnits; }

    public Integer getOrderWorth() { return orderWorth; }
    public Integer getTotalPayable() { return totalPayable; }
    public void setOrderWorthAndTotalPayable(Integer orderWorth, Integer otherCharges) {
        this.orderWorth = orderWorth;
        this.totalPayable = this.orderWorth + otherCharges;
    }

    public String getFromAddress() { return fromAddress; }
    public void setFromAddress(String fromAddress) { this.fromAddress = fromAddress; }

    public String getToAddress() { return toAddress; }
    public void setToAddress(String toAddress) { this.toAddress = toAddress; }

    public OrderStatus getStatus() { return status; }
    public void setStatus(OrderStatus status) { this.status = status; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public LocalDateTime getDate() { return date; }
    public void setDate(LocalDateTime date) { this.date = date; }

    public PaymentStatus getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(PaymentStatus paymentStatus) { this.paymentStatus = paymentStatus; }

    public LocalDateTime getPaymentDate() { return paymentDate; }
    public void setPaymentDate(LocalDateTime paymentDate) { this.paymentDate = paymentDate; }

    public LocalDate getDeliveredDate() { return deliveredDate; }
    public void setDeliveredDate(LocalDate deliveredDate) { this.deliveredDate = deliveredDate; }

    public Float getUnitPrice() { return unitPrice; }
    public void setUnitPrice(Float unitPrice) { this.unitPrice = unitPrice; }

    public Role getCancelledby() { return cancelledby; }
    public void setCancelledby(Role cancelledby) { this.cancelledby = cancelledby; }

//    public String getSellerId() { return sellerId; }
//    public void setSellerId(String sellerId) { this.sellerId = sellerId; }
}
