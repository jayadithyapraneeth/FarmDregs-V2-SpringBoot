package com.springboottransition.farmdregs_v2_springboot.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "inventorydetails")
public class InventoryDetails {
    @Id
    @Column(name = "cropid", length = 30, nullable = false)
    private String cropId;

    @Column(name = "categoryid", length = 30)
    private String categoryId;

    @Column(name = "unitsavailable", nullable = false)
    private Integer unitsAvailable;

    @Column(name = "unittype", length = 20, nullable = false)
    private String unitType;

    @Lob
    @Column(name = "productimage", columnDefinition = "LONGBLOB")
    private byte[] productImage;

    @Column(name="minpriceperunit", nullable = false)
    private Integer minPricePerUnit;

    @Column(name="maxpriceperunit", nullable = false)
    private Integer maxPricePerUnit;

    public InventoryDetails() {}

    public String getCropId() {
        return cropId;
    }
    public void setCropId(String cropId) {
        this.cropId = cropId;
    }

    public String getCategoryId() {
        return categoryId;
    }
    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId;
    }

    public Integer getUnitsAvailable() {
        return unitsAvailable;
    }
    public void setUnitsAvailable(Integer unitsAvailable) {
        this.unitsAvailable = unitsAvailable;
    }

    public String getUnitType() {
        return unitType;
    }
    public void setUnitType(String unitType) {
        this.unitType = unitType;
    }

    public byte[] getProductImage() {
        return productImage;
    }
    public void setProductImage(byte[] productImage) {
        this.productImage = productImage;
    }

    public Integer getMinPricePerUnit() {
        return minPricePerUnit;
    }

    public void setMinPricePerUnit(Integer minPricePerUnit) {
        this.minPricePerUnit = minPricePerUnit;
    }

    public Integer getMaxPricePerUnit() {
        return maxPricePerUnit;
    }

    public void setMaxPricePerUnit(Integer maxPricePerUnit) {
        this.maxPricePerUnit = maxPricePerUnit;
    }
}