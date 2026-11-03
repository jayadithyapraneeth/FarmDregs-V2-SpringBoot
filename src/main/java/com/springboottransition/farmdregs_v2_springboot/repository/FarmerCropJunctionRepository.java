package com.springboottransition.farmdregs_v2_springboot.repository;

import com.springboottransition.farmdregs_v2_springboot.entity.FarmerCropJunction;

import com.springboottransition.farmdregs_v2_springboot.entity.FarmerCropJunctionId;

import org.springframework.data.jpa.repository.JpaRepository;

import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FarmerCropJunctionRepository extends JpaRepository<FarmerCropJunction, FarmerCropJunctionId> {
    //List<FarmerCropJunction> findByIdFarmerId(String farmerId);
    List<FarmerCropJunction> findByIdCropId(String cropId);

    @Query(value="SELECT f.productimage FROM farmercropjunction f WHERE f.cropid = :cropId AND f.farmerid = :farmerId", nativeQuery = true)
    Optional<byte[]> findProductImageByCropIdAndFarmerId(@Param("cropId") String cropId, @Param("farmerId") String farmerId);

    @Query(value = "SELECT productimage FROM farmercropjunction WHERE cropid = :cropId AND productimage IS NOT NULL LIMIT 1", nativeQuery = true)
    Optional<byte[]> findProductImageByCropId(@Param("cropId") String cropId);

    @Query(value = "SELECT a.farmerid AS farmerid, b.fullname AS farmerName, CAST(b.phoneno AS CHAR) AS contactNumber, b.farmeraddress AS location, a.priceperunit AS pricePerUnit, a.noofunitsavailable AS noOfUnitsAvailable FROM farmercropjunction a JOIN farmerdetails b ON a.farmerid = b.farmerid WHERE a.cropid = :cropId", nativeQuery = true)
    List<FarmerProductDetailProjection> findFarmerDetailsByCropId(@Param("cropId") String cropId);

    @Query(value = "SELECT cropid, MIN(priceperunit) AS minPrice, MAX(priceperunit) AS maxPrice FROM farmercropjunction WHERE cropid = :cropId", nativeQuery = true)
    PriceRangeProjection findPriceRangeByCropId(@Param("cropId") String cropId);

    @Query(value = "SELECT f.cropid AS cropId, i.categoryid AS categoryId, f.noofunitsavailable AS noOfUnitsAvailable, f.priceperunit AS pricePerUnit, f.totalworth AS totalWorth, case when noofunitsavailable > 0 then 'available' else 'not available' end as availabilityStatus FROM farmercropjunction f JOIN inventorydetails i ON f.cropid = i.cropid WHERE f.farmerid = :farmerId", nativeQuery = true)
    List<ExistingProductDTOProjection> findFarmerProductsWithCategory(@Param("farmerId") String farmerId);

    @Query(value = "SELECT DISTINCT b.farmeraddress FROM farmercropjunction a JOIN farmerdetails b ON a.farmerid = b.farmerid WHERE a.noofunitsavailable > 0", nativeQuery = true)
    List<String> findDistinctFarmerLocations();

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value="UPDATE farmercropjunction f SET f.noofunitsavailable = :units, f.priceperunit = :price WHERE f.cropid = :cropId AND f.farmerid = :farmerId", nativeQuery = true)
    int updateStockAndPrice(@Param("cropId") String cropId, @Param("farmerId") String farmerId, @Param("units") Integer units, @Param("price") Integer price);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value="delete from farmercropjunction where cropid = :cropId and farmerid = :farmerId", nativeQuery = true)
    int deleteByCropIdAndFarmerId(@Param("cropId") String cropId, @Param("farmerId") String farmerId);
}