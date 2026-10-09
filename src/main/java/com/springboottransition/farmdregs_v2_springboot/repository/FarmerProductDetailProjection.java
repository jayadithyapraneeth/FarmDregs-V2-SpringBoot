package com.springboottransition.farmdregs_v2_springboot.repository;

public interface FarmerProductDetailProjection {
    String getFarmerId();
    String getFarmerName();
    String getContactNumber();
    String getLocation();
    Integer getPricePerUnit();
    Integer getNoOfUnitsAvailable();
}
