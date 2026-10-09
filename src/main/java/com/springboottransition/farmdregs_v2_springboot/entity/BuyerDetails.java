package com.springboottransition.farmdregs_v2_springboot.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "buyerdetails")
public class BuyerDetails {

    @Id
    @Column(name = "buyerid", length = 30, nullable = false)
    private String buyerId;

    @Column(name = "industryname", length = 30, nullable = false)
    private String industryName;

    @Column(name = "industryid", length = 15, nullable = false)
    private String industryId;

    @Column(name = "contactpersonname", length = 30, nullable = false)//communication handler name
    private String contactPersonName;

    @Column(name = "contactno", precision = 10, scale = 0, nullable = false, unique = true)//communications handler contact phone number
    private BigDecimal contactNo;

    @Column(name = "emailid", length = 70, nullable = false)
    private String emailId;

    @Column(name = "industryaddress", columnDefinition = "TEXT", nullable = false)
    private String industryAddress;

    @Column(name = "industrytype", length = 50, nullable = false)
    private String industryType;

    @Column(name = "dateregistered", nullable = false)
    private LocalDateTime dateRegistered;


    //Getter and Setter methods
    public BuyerDetails() {}

    public String getBuyerId() {
        return buyerId;
    }
    public void setBuyerId(String buyerId) {
        this.buyerId = buyerId;
    }

    public String getIndustryName() {
        return industryName;
    }
    public void setIndustryName(String industryName) {
        this.industryName = industryName;
    }

    public String getIndustryId() {
        return industryId;
    }
    public void setIndustryId(String industryId) {
        this.industryId = industryId;
    }

    public BigDecimal getContactNo() {
        return contactNo;
    }
    public void setContactNo(BigDecimal contactNo) {
        this.contactNo = contactNo;
    }

    public String getEmailId() {
        return emailId;
    }
    public void setEmailId(String emailId) {
        this.emailId = emailId;
    }

    public String getIndustryAddress() {
        return industryAddress;
    }
    public void setIndustryAddress(String industryAddress) {
        this.industryAddress = industryAddress;
    }

    public String getIndustryType() {
        return industryType;
    }
    public void setIndustryType(String industryType) {
        this.industryType = industryType;
    }

    public LocalDateTime getDateRegistered() {
        return dateRegistered;
    }
    public void setDateRegistered(LocalDateTime dateRegistered) {
        this.dateRegistered = dateRegistered;
    }

    public String getContactPersonName() { return contactPersonName; }
    public void setContactPersonName(String contactPersonName){ this.contactPersonName = contactPersonName; }

}
