package com.springboottransition.farmdregs_v2_springboot.dto;

import java.math.BigDecimal;

public class FarmerProfileUpdateDTO {
        private String fullname;
        private String emailid;
        private BigDecimal phoneno;
        private String farmeraddress;
        private byte[] profilepicture;

        public String getFullName() {
            return this.fullname;
        }public void setFullName(String fullname) {
            this.fullname = fullname;
        }

        public String getEmailId() {
            return this.emailid;
        }public void setEmailId(String emailid) {
            this.emailid = emailid;
        }

        public BigDecimal getPhoneNo() {
            return this.phoneno;
        }public void setPhoneNo(BigDecimal phoneno) {
            this.phoneno = phoneno;
        }

        public String getFarmerAddress() {
            return this.farmeraddress;
        }public void setFarmerAddress(String address) {
            this.farmeraddress = address;
        }

        public byte[] getProfilePicture() { return this.profilepicture; }public void setProfilePicture(byte[] profilepicture) { this.profilepicture = profilepicture; }

}
