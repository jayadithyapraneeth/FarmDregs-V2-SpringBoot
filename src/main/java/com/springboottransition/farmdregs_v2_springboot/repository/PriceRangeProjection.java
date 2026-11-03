package com.springboottransition.farmdregs_v2_springboot.repository;

public interface PriceRangeProjection {
    Integer getMinPrice(String cropid);
    Integer getMaxPrice(String cropid);
}
