package com.springboottransition.farmdregs_v2_springboot.repository;

import com.springboottransition.farmdregs_v2_springboot.entity.BuyerDetails;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Optional;

@Repository
public interface BuyerDetailsRepository extends JpaRepository<BuyerDetails, String> {
    Optional<BuyerDetails> findByEmailId(String emailId);
    Optional<BuyerDetails> findById(String buyerId);

    boolean existsByBuyerId(String buyerId);
    boolean existsByEmailId(String emialId);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value="update buyerdetails set industryname = :industryname, industrytype = :industrytype, emailid = :email, contactno = :phone, industryaddress = :industryaddress where buyerid = :buyerid", nativeQuery = true)
    int updateBuyerDetails(String industryname, String industrytype, String email, BigDecimal phone, String industryaddress, String buyerid);
}




