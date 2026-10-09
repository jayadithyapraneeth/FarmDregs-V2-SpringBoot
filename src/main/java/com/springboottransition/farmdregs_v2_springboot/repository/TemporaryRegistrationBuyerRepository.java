package com.springboottransition.farmdregs_v2_springboot.repository;

import com.springboottransition.farmdregs_v2_springboot.entity.TemporaryRegistrationBuyer;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface TemporaryRegistrationBuyerRepository extends JpaRepository<TemporaryRegistrationBuyer, String> {
        Optional<TemporaryRegistrationBuyer> findByEmailId(String emailId);

        //there is no need to create an insert statement, because we are using repo.saveAndFlush() method
        //there is no need to create a delete statement, because we are using repo.delete() method

}
