package com.springboottransition.farmdregs_v2_springboot.repository;

import com.springboottransition.farmdregs_v2_springboot.entity.TemporaryRegistrationFarmer;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface TemporaryRegistrationFarmerRepository extends JpaRepository<TemporaryRegistrationFarmer, String> {
    Optional<TemporaryRegistrationFarmer> findByEmailId(String emailId);

    //there is no need to create an insert statement, because we are using repo.saveAndFlush() method
    //there is no need to create a delete statement, because we are using repo.delete() method
}

