package com.springboottransition.farmdregs_v2_springboot.repository;

import com.springboottransition.farmdregs_v2_springboot.entity.LoginCredentials;
import com.springboottransition.farmdregs_v2_springboot.entity.Role;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface LoginCredentialsRepository extends JpaRepository<LoginCredentials, String> {
    LoginCredentials findByUserIdAndRole(String userid, Role role);

    //there is no need to create an insert statement, because we are using repo.saveAndFlush() method

    @Query(value = "SELECT COUNT(a.userid) FROM logincredentials a JOIN buyerdetails b ON a.userid = b.buyerid WHERE b.emailid = :email AND a.password = :password", nativeQuery = true)
    int countMatchingBuyerCredentials(@Param("email") String email, @Param("password") String password);

    @Query(value = "SELECT COUNT(a.userid) FROM logincredentials a JOIN farmerdetails b ON a.userid = b.farmerid WHERE b.emailid = :email AND a.password = :password", nativeQuery = true)
    int countMatchingSellerCredentials(@Param("email") String email, @Param("password") String password);

    LoginCredentials findByUserId(String userid);
}