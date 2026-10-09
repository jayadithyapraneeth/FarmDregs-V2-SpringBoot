package com.springboottransition.farmdregs_v2_springboot.repository;

import java.math.BigDecimal;

public interface ExistingProductDTOProjection {//this will be used as a Read only DTO
    String getCropId();
    String getCategoryId();
    Integer getNoOfUnitsAvailable();
    Double getPricePerUnit();
    Double getTotalWorth();
    String getAvailabilityStatus();
}
