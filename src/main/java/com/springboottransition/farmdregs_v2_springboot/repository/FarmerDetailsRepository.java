package com.springboottransition.farmdregs_v2_springboot.repository;

import com.springboottransition.farmdregs_v2_springboot.entity.FarmerDetails;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Optional;

public interface FarmerDetailsRepository extends JpaRepository<FarmerDetails, String > {
    Optional<FarmerDetails> findByEmailId(String emailId );

    //there is no need to create an insert statement, because we are using repo.saveAndFlush() method

    boolean existsByFarmerIdAndEmailId(String farmerId, String emailId);
    boolean existsByEmailId(String emailId);
    boolean existsByFarmerId(String farmerId);

    Optional<FarmerDetails> findById(String farmerId);

    @Query(value="SELECT f.profilepicture FROM farmerdetails f WHERE f.farmerid = :farmerId", nativeQuery = true)
    Optional<byte[]> findProfilePictureByFarmerId(@Param("farmerId") String farmerId);
}


