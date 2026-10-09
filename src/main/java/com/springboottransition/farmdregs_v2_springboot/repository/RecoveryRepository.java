package com.springboottransition.farmdregs_v2_springboot.repository;

import com.springboottransition.farmdregs_v2_springboot.entity.LoginCredentials;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface RecoveryRepository extends JpaRepository<LoginCredentials, String> {//the main entity and it primary key
        @Query("select userid, password from logincredentials a, (select buyerid from buyerdetails where emailid = :email) b where a.userid = b.buyerid")
        LoginCredentials getBuyerId1(@Param("email") String email);//recovering the userid

        @Query("select userid, password from logincredentials a, (select farmerid from farmerdetails where emailid = :email) b where a.userid = b.farmerid")
        LoginCredentials getFarmerId1(@Param("email") String email);//recovering the userid

        @Query("select password,userid from logincredentials a, (select buyerid from buyerdetails where emailid = :email) b where a.userid = b.buyerid and a.userid = :userid")
        String getBuyerId2(@Param("email") String email, @Param("userid") String userid);//recovering the password

        @Query("select password, userid from logincredentials a, (select farmerid from farmerdetails where emailid = :email) b where a.userid = b.farmerid and a.userid = :userid")
        String getFarmerId2(@Param("email") String email, @Param("userid") String userid);//recovering the password

        //we cannot change the initial authentication credentials, right? that is why we are only altering the password, not the email id and userid
        @Modifying(clearAutomatically = true, flushAutomatically = true)
        @Query("update logincredentials l inner join buyerdetails b on l.userid = b.buyerid set l.password = :newPassword where b.emailid = :emailid")
        int updateBuyerPasswordByEmailId(@Param("newPassword") String newPassword, @Param("email") String email);

        @Modifying(clearAutomatically = true, flushAutomatically = true)
        @Query("update logincredentials l inner join farmerdetails b on l.userid = b.farmerid set l.password = :newPassword where b.emailid = :emailid")
        int updateFarmerPasswordByEmailId(@Param("newPassword") String newPassword, @Param("email") String email);

        @Query("select l.password from logincredentials l inner join buyerdetails b on l.userid = b.buyerid where b.emailid = :emailid")
        String getBuyerPasswordByEmailId(@Param("emailid") String emailid);

        @Query("select l.password from logincredentials l inner join buyerdetails b on l.userid = b.buyerid where b.emailid = :emailid")
        String getSellerPasswordByEmailId(@Param("emailid") String email);
}


