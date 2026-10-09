package com.springboottransition.farmdregs_v2_springboot.dto;

import java.math.BigDecimal;

public class BuyerProfileUpdateDTO {

    private String industryname;
    private String industrytype;
    private String email;
    private BigDecimal phone;
    private BigDecimal alternatephone;
    private String gstin;
    private String address;

    public String getIndustryname() {
        return industryname;
    }public void setIndustryname(String industryname) {
        this.industryname = industryname;
    }

    public String getIndustrytype() {
        return industrytype;
    }public void setIndustrytype(String industrytype) {
        this.industrytype = industrytype;
    }

    public String getEmail() {
        return email;
    }public void setEmail(String email) {
        this.email = email;
    }

    public BigDecimal getPhone() {
        return phone;
    }public void setPhone(BigDecimal phone) {
        this.phone = phone;
    }

    public BigDecimal getAlternatephone() {
        return alternatephone;
    }public void setAlternatephone(BigDecimal alternatephone) {
        this.alternatephone = alternatephone;
    }

    public String getGstin() {
        return gstin;
    }public void setGstin(String gstin) {
        this.gstin = gstin;
    }

    public String getAddress() {
        return address;
    }public void setAddress(String address) {
        this.address = address;
    }
}
