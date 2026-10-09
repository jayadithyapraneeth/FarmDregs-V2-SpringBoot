package com.springboottransition.farmdregs_v2_springboot.repository;

import com.springboottransition.farmdregs_v2_springboot.entity.BuyerCropJunction;
import com.springboottransition.farmdregs_v2_springboot.entity.BuyerCropJunctionId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BuyerCropJunctionRepository extends JpaRepository<BuyerCropJunction, BuyerCropJunctionId> {//this interface should include the Embedded key class also
    List<BuyerCropJunction> findByIdBuyerId(BuyerCropJunctionId buyerCropJunctionId);

    //currently we are not using BuyerCropJunction entity anywhere in the project

}
