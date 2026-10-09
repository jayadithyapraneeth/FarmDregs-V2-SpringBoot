package com.springboottransition.farmdregs_v2_springboot.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "farmerdetails")
public class FarmerDetails {
    @Id
    @Column(name = "farmerid", length = 15, nullable = false)
    private String farmerId;

    @Column(name = "fullname", length = 100, nullable = false)
    private String fullName;

    @Column(name = "farmeraddress", columnDefinition = "TEXT", nullable = false)
    private String farmerAddress;

    @Column(name = "phoneno", precision = 10, scale = 0, nullable = false, unique = true)
    private BigDecimal phoneNo;

    @Column(name = "emailid", length = 70)
    private String emailId;

    @Column(name = "dateregistered", nullable = false)
    private LocalDateTime dateRegistered;

    @Lob
    @Column(name = "profilepicture", columnDefinition = "LONGBLOB")
    private byte[] profilePicture;

    //Getter and Setter methods
    public FarmerDetails() {}

    public String getFarmerId() {
        return farmerId;
    }
    public void setFarmerId(String farmerId) {
        this.farmerId = farmerId;
    }

    public String getFullName() {
        return fullName;
    }
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getFarmerAddress() {
        return farmerAddress;
    }
    public void setFarmerAddress(String farmerAddress) {
        this.farmerAddress = farmerAddress;
    }

    public BigDecimal getPhoneNo() {
        return phoneNo;
    }
    public void setPhoneNo(BigDecimal phoneNo) {
        this.phoneNo = phoneNo;
    }

    public String getEmailId() {
        return emailId;
    }
    public void setEmailId(String emailId) {
        this.emailId = emailId;
    }

    public LocalDateTime getDateRegistered() {
        return dateRegistered;
    }
    public void setDateRegistered(LocalDateTime dateRegistered) {
        this.dateRegistered = dateRegistered;
    }

    public byte[] getProfilePicture() {
        return profilePicture;
    }
    public void setProfilePicture(byte[] profilePicture) {
        this.profilePicture = profilePicture;
    }
}
