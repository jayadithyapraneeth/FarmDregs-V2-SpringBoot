package com.springboottransition.farmdregs_v2_springboot.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;


@Entity
@Table(name = "temporaryregistrationfarmer")
public class TemporaryRegistrationFarmer {

    @Id
    @Column(name = "regtoken", length = 100, nullable = false)
    private String regToken;

    @Column(name = "fullname", length = 100, nullable = false)
    private String fullname;

    @Column(name = "farmerid", length = 30, nullable = false)
    private String username;

    @Column(name = "phoneno", precision = 10, scale = 0, nullable = false)
    private BigDecimal phoneno;

    @Column(name = "emailid", length = 70, nullable = false)
    private String email;

    @Column(name = "address", columnDefinition = "TEXT", nullable = false)
    private String location;

    @Column(name = "farmerpassword", length = 100, nullable = false)
    private String password;

    @Column(name = "otp", length = 6)//to handle the otp easily, it is defined as varchar(6) in the DB - but restricted the exact length to 6
    private String otp;

    public TemporaryRegistrationFarmer() {}

    public String getRegToken() { return regToken; }
    public void setRegToken(String regToken) { this.regToken = regToken; }

    public String getFullName() { return fullname; }
    public void setFullName(String fullName) { this.fullname = fullName; }

    public String getFarmerId() { return username; }
    public void setFarmerId(String farmerId) { this.username = farmerId; }

    public BigDecimal getPhoneno() { return phoneno; }
    public void setPhoneno(BigDecimal phoneno) { this.phoneno = phoneno; }

    public String getEmailId() { return email; }
    public void setEmailId(String emailId) { this.email = emailId; }

    public String getAddress() { return location; }
    public void setAddress(String address) { this.location = address; }

    public String getFarmerPassword() { return password; }
    public void setFarmerPassword(String farmerPassword) { this.password = farmerPassword; }

    public String getOtp() { return otp; }
    public void setOtp(String otp) { this.otp = otp; }
}
