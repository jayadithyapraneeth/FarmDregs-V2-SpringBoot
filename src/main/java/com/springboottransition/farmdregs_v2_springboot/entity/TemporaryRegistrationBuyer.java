package com.springboottransition.farmdregs_v2_springboot.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
@Entity
@Table(name = "temporaryregistrationbuyer")
public class TemporaryRegistrationBuyer {
    @Id
    @Column(name = "regtoken", length = 100, nullable = false)
    private String regToken;

    @Column(name = "industryname", length = 30, nullable = false)
    private String industryname;

    @Column(name = "industryid", length = 15, nullable = false)
    private String industryid;

    @Column(name = "contactno", precision = 10, scale = 0, nullable = false, unique = true)
    private BigDecimal phoneno;

    @Column(name = "emailid", length = 70, nullable = false, unique = true)
    private String emailid;

    @Column(name = "industryaddress", columnDefinition = "TEXT", nullable = false)
    private String industrylocation;

    @Column(name = "industrytype", length = 50, nullable = false)
    private String industrytype;

    @Column(name = "industrypassword", length = 100, nullable = false)
    private String password;

    @Column(name = "contactpersonname", length = 30, nullable = false)
    private  String contactpersonname;

    @Column(name = "otp", length = 6)
    private String otp;

    public TemporaryRegistrationBuyer() {}

    public String getRegToken() {
        return regToken;
    }
    public void setRegToken(String regToken) {
        this.regToken = regToken;
    }

    public String getIndustryName() {
        return industryname;
    }
    public void setIndustryName(String industryName) {
        this.industryname = industryName;
    }

    public String getIndustryId() {
        return industryid;
    }
    public void setIndustryId(String industryId) {
        this.industryid = industryId;
    }

    public BigDecimal getContactNo() {
        return phoneno;
    }
    public void setContactNo(BigDecimal contactNo) {
        this.phoneno = contactNo;
    }

    public String getEmailId() {
        return emailid;
    }
    public void setEmailId(String emailId) {
        this.emailid = emailId;
    }

    public String getIndustryAddress() {
        return industrylocation;
    }
    public void setIndustryAddress(String industryAddress) {
        this.industrylocation = industryAddress;
    }

    public String getIndustryType() {
        return industrytype;
    }
    public void setIndustryType(String industryType) {
        this.industrytype = industryType;
    }

    public String getIndustryPassword() { return password;}
    public void setIndustryPassword(String industryPassword) { this.password = industryPassword; }

    public String getOtp() {
        return otp;
    }
    public void setOtp(String otp) {
        this.otp = otp;
    }

    public String getContactPersonName() {
        return contactpersonname;
    }
    public void setContactPersonName(String contactpersonname) {
        this.contactpersonname = contactpersonname;
    }
}
