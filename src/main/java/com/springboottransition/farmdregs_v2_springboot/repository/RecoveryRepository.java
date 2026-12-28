package com.springboottransition.farmdregs_v2_springboot.repository;

import com.springboottransition.farmdregs_v2_springboot.entity.LoginCredentials;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface RecoveryRepository extends JpaRepository<LoginCredentials, String> {//the main entity and it primary key
        @Query(value="select userid, password from logincredentials a, (select buyerid from buyerdetails where emailid = :email) b where a.userid = b.buyerid", nativeQuery = true)
        LoginCredentials getBuyerId1(@Param("email") String email);//recovering the userid

        @Query(value="select userid, password from logincredentials a, (select farmerid from farmerdetails where emailid = :email) b where a.userid = b.farmerid", nativeQuery = true)
        LoginCredentials getFarmerId1(@Param("email") String email);//recovering the userid

        @Query(value="select Count(userid) from logincredentials a, (select buyerid from buyerdetails where emailid = :email) b where a.userid = b.buyerid and a.userid = :userid", nativeQuery = true)
        Integer getBuyerId2(@Param("email") String email, @Param("userid") String userid);//recovering the password

        @Query(value="select Count(userid) from logincredentials a, (select farmerid from farmerdetails where emailid = :email) b where a.userid = b.farmerid and a.userid = :userid", nativeQuery = true)
        Integer getFarmerId2(@Param("email") String email, @Param("userid") String userid);//recovering the password

        //we cannot change the initial authentication credentials, right? that is why we are only altering the password, not the email id and userid
        @Modifying(clearAutomatically = true, flushAutomatically = true)
        @Query(value="update logincredentials l inner join buyerdetails b on l.userid = b.buyerid set l.password = :newPassword where b.emailid = :emailid", nativeQuery = true)
        int updateBuyerPasswordByEmailId(@Param("newPassword") String newPassword, @Param("emailid") String email);

        @Modifying(clearAutomatically = true, flushAutomatically = true)
        @Query(value="update logincredentials l inner join farmerdetails b on l.userid = b.farmerid set l.password = :newPassword where b.emailid = :emailid",nativeQuery = true)
        int updateFarmerPasswordByEmailId(@Param("newPassword") String newPassword, @Param("emailid") String email);

        @Query(value="select l.password from logincredentials l inner join buyerdetails b on l.userid = b.buyerid where b.emailid = :emailid", nativeQuery = true)
        String getBuyerPasswordByEmailId(@Param("emailid") String email);

        @Query(value="select l.password from logincredentials l inner join farmerdetails b on l.userid = b.farmerid where b.emailid = :emailid", nativeQuery = true)
        String getSellerPasswordByEmailId(@Param("emailid") String email);
}


