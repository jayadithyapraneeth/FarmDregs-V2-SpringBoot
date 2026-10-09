package com.springboottransition.farmdregs_v2_springboot.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.io.Serializable;
import java.util.Objects;

@Embeddable
public class FarmerCropJunctionId implements Serializable {
    @Column(name = "cropid", length = 30, nullable = false) private String cropId;
    @Column(name = "farmerid", length = 15, nullable = false) private String farmerId;

    public FarmerCropJunctionId() {}

    public FarmerCropJunctionId(String cropId, String farmerId) {
        this.cropId = cropId; this.farmerId = farmerId;
    }

    public String getCropId() {
        return cropId;
    }
    public void setCropId(String cropId) {
        this.cropId = cropId;
    }

    public String getFarmerId() {
        return farmerId;
    }
    public void setFarmerId(String farmerId) {
        this.farmerId = farmerId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;

        FarmerCropJunctionId that = (FarmerCropJunctionId) o;
        return Objects.equals(cropId, that.cropId) && Objects.equals(farmerId, that.farmerId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(cropId, farmerId);
    }
}
