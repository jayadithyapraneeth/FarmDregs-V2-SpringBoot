package com.springboottransition.farmdregs_v2_springboot.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "farmercropjunction")
public class FarmerCropJunction {
    @EmbeddedId
    private FarmerCropJunctionId id;

    @Column(name = "noofunitsavailable", nullable = false)
    private Integer noOfUnitsAvailable;

    @Column(name = "priceperunit", nullable = false)
    private Integer pricePerUnit;

    @Column(name = "totalworth", insertable = false, updatable = false)
    private Integer totalWorth;

    @Lob
    @Column(name = "productimage", columnDefinition = "BLOB")
    private byte[] productImage;

    @Column(name = "productdescription", columnDefinition = "TEXT")
    private String productDescription;

    public FarmerCropJunction() {}

    public FarmerCropJunctionId getId() {
        return id;
    } public void setId(FarmerCropJunctionId id) {
        this.id = id;
    }

    public Integer getNoOfUnitsAvailable() {
        return noOfUnitsAvailable;
    }
    public void setNoOfUnitsAvailable(Integer noOfUnitsAvailable) {
        this.noOfUnitsAvailable = noOfUnitsAvailable;
    }

    public Integer getPricePerUnit() {
        return pricePerUnit;
    } public void setPricePerUnit(Integer pricePerUnit) {
        this.pricePerUnit = pricePerUnit;
    }

    public Integer getTotalWorth() {
        return totalWorth;
    }

    public byte[] getProductImage() {
        return productImage;
    } public void setProductImage(byte[] productImage) {
        this.productImage = productImage;
    }

    public String getProductDescription() {
        return productDescription;
    }public void setProductDescription(String productDescription) {
        this.productDescription = productDescription;
    }
}
