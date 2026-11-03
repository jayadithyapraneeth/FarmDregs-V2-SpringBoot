package com.springboottransition.farmdregs_v2_springboot.repository;

import com.springboottransition.farmdregs_v2_springboot.entity.InventoryDetails;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface InventoryDetailsRepository extends JpaRepository<InventoryDetails, String> {

    //there is no need to create an insert statement, because, the DB triggers always add or update the inventory details when ever the farmer adds or removes a product

    @Query(value = "SELECT i.productimage FROM inventorydetails i WHERE i.cropid = :cropId", nativeQuery = true)
    Optional<byte[]> findProductImageByCropId(@Param("cropId") String cropId);
}
