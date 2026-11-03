package com.springboottransition.farmdregs_v2_springboot.service;

import com.springboottransition.farmdregs_v2_springboot.dto.LoginRequestDTO;
import com.springboottransition.farmdregs_v2_springboot.dto.LoginResponseDTO;
import com.springboottransition.farmdregs_v2_springboot.entity.*;
import com.springboottransition.farmdregs_v2_springboot.entity.Role;

import com.springboottransition.farmdregs_v2_springboot.repository.*;

import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;

@Service
public class AuthService {
    @Autowired private LoginCredentialsRepository loginRepo;
    @Autowired private FarmerDetailsRepository farmerRepo;
    @Autowired private BuyerDetailsRepository buyerRepo;
    @Autowired private RecoveryRepository recoveryRepo;

    @Autowired private PasswordEncoder passwordEncoder;

    @Autowired private EmailService emailService;

    public LoginResponseDTO authenticate(LoginRequestDTO requestDTO, HttpSession session) {
        LoginCredentials user = loginRepo.findByUserIdAndRole( requestDTO.getUserid(), requestDTO.getRole() );

        System.out.println("authservice: "+user.toString());

        if (user == null) {
            System.out.println("authservice: user object is null");
            return new LoginResponseDTO(false, "Invalid username or role.", null, null, null);
        }else if(!user.getPassword().equalsIgnoreCase(requestDTO.getPassword())){//!passwordEncoder.matches(requestDTO.getPassword(), user.getPassword())){
            System.out.println("authservice: password not matched");
            System.out.println("authservice: "+user.getUserId() + user.getPassword() + user.getRole());
            return new LoginResponseDTO(false, "Invalid password.", null, null, null);
        }

        System.out.println("authservice: password matched");

        String displayName = null;//user.getUserId();

        //block to display the user's Full name at homepage
        if (user.getRole() == Role.seller) {
            Optional<FarmerDetails> farmer = farmerRepo.findById(user.getUserId());
            if (farmer.isPresent())
                displayName = farmer.get().getFullName();
        } else if (user.getRole() == Role.buyer) {
            Optional<BuyerDetails> buyer = buyerRepo.findById(user.getUserId());
            if (buyer.isPresent())
                displayName = buyer.get().getIndustryName();
        }else{
            return new LoginResponseDTO(false, "Login failed: Role not matched",null, null, null );
        }

//        session.setAttribute("userid", user.getUserId());
//        session.setAttribute("role", user.getRole().name());
//        session.setAttribute("currentusername", displayName);
//        session.setAttribute("loginstatus", "alive");

        return new LoginResponseDTO(true, "Login successful", user.getUserId(), displayName, user.getRole().name());
    }

    public void logout(HttpSession session) {
        if (session != null) {
            session.setAttribute("loginstatus", "died");
            session.invalidate();
        }
    }

    public String processForgotUserId(String email, String password, String role){

        LoginCredentials retrievedCredentials = null;

        if(role.equalsIgnoreCase("buyer")) {
            retrievedCredentials = recoveryRepo.getBuyerId1(email);
        }else if(role.equalsIgnoreCase("seller")) {
            retrievedCredentials = recoveryRepo.getFarmerId1(email);
        }

        if(retrievedCredentials == null) return null;

        if(passwordEncoder.matches(password, retrievedCredentials.getPassword())) {
                System.out.println("status sent to the page: userid found");
                System.out.println("mail directed to the user");
                return retrievedCredentials.getUserId();

        }else {//if there are multiple accounts with the same email id and retrievedPassword, then we cannot send the userid to the email id
                System.out.println("status sent to the page: userid not found");
                return null;
        }

    }

    public boolean processForgotPassword(String email, String userid, String role){

        //LoginCredentials retrievedCredentials = null;
        //StringBuilder retrievedCredentials = null;
        int userAccountExistence = 0;

        //if there is no user found for the query, then the count will be 0, not null
        if(role.equalsIgnoreCase("buyer")) {
            userAccountExistence = recoveryRepo.getBuyerId2(email, userid);
        }else if(role.equalsIgnoreCase("seller")) {
            userAccountExistence = recoveryRepo.getFarmerId2(email, userid);
        }

        if(userAccountExistence == 0) {
            System.out.println("status sent to the page: userid not found");
            return false;
        }else{
            System.out.println("status sent to the page: userid found");
            return true;
        }
    }

    public int processResetPassword(String email, String userEnteredOldPassword, String role) {
        boolean passwordResetStatus = false;
        StringBuilder retrievedOldPassword = null;
        if(role.equalsIgnoreCase("buyer")){
            retrievedOldPassword = new StringBuilder(recoveryRepo.getBuyerPasswordByEmailId(email));
        }else if(role.equalsIgnoreCase("seller")){
            retrievedOldPassword = new StringBuilder(recoveryRepo.getSellerPasswordByEmailId(email));
        }

        if(retrievedOldPassword == null){
            return 0;//user not found by email id
        }else if(!passwordEncoder.matches(userEnteredOldPassword, retrievedOldPassword.toString())){
            return -1;
        }
        //safety is important than speed

        return 1;

    }

//    public boolean processNewPasswordSetup(String userId, String newPassword, String role) {
//        boolean newPasswordsetupStatus = false;
//        int updateStatus = 0;
//        if(role.equalsIgnoreCase("buyer")){
//            updateStatus = recoveryRepo.setupNewPasswordByUserId(passwordEncoder.encode(newPassword), userId);
//        }else if(role.equalsIgnoreCase("seller")){
//            updateStatus = recoveryRepo.setupNewPasswordByUserId(passwordEncoder.encode(newPassword), userId);
//        }
//
//        if(updateStatus == 1){
//            System.out.println("New Password Setup confirmation email sent to the user");
//            return true;
//        }else if(updateStatus > 1){
//            System.out.println("Error: Multiple Ids found");
//            return false;
//        }else if(updateStatus == 0){
//            System.out.println("Error: Incorrect old password entered");
//            return false;
//        }else{
//            System.out.println("Email not sent: User not found");
//            return false;
//        }
//    }

//    public int assignNewPassword(String newPassword, String userid, String oldPassword){
//        LoginCredentials userExistence = loginRepo.findByUserId(userid);
//
//        if(userExistence != null){//user exists
//            if(passwordEncoder.matches(oldPassword, userExistence.getPassword())){//old password matched
//                return recoveryRepo.setupNewPasswordByUserId(userid, passwordEncoder.encode(newPassword));
//            }else{
//                return 0;//password mismatch
//            }
//        }else {
//            return -1;//userid not found
//        }
//    }

    public boolean verifyOTP(Map<String, String> payload, HttpSession session) {
        String purpose = payload.get("purpose");//it decides the message for different intents, like tosenduserid, tosendpassword, and toupdatepassword
        String email = payload.get("email");
        Object sessionstoredotp = session.getAttribute(email);
        String userenteredotp = payload.get("code");

        if(sessionstoredotp != null && sessionstoredotp.toString().equalsIgnoreCase(userenteredotp)){
            if(purpose.equalsIgnoreCase("tosenduserid")){
                processPurpose(purpose,email,session);
                session.removeAttribute(email);//remove otp from the session
                return true;
            }else if(purpose.equalsIgnoreCase("toresetpassword") || purpose.equalsIgnoreCase("toupdatepassword")){
                try{
                    int updatestatus = 0;
                    String role = session.getAttribute("role").toString();

                    if(role.equalsIgnoreCase("buyer"))
                        updatestatus = recoveryRepo.updateBuyerPasswordByEmailId(session.getAttribute("newPassword").toString(),email);//this newPassword is encrypted in the initial phase only: at reset-password endpoint
                    else
                        updatestatus = recoveryRepo.updateFarmerPasswordByEmailId(session.getAttribute("newPassword").toString(),email);//this newPassword is encrypted in the initial phase only: at reset-password endpoint

                    return updatestatus == 1;
                }catch(Exception e){
                    System.err.println("found purpose is : "+purpose);
                    System.err.println(e.getMessage());
                    return false;
                }finally{
                    session.removeAttribute("email");
                    session.removeAttribute("newPassword");
                    session.invalidate();//the user will start a new session by logging in with new credentials
                }
            }else{
                return false;
            }

        }
        else{
            return false;
        }
        //Map<String, String> verificationstatus = new HashMap<>();

//        if(!sessionstoredotp.equalsIgnoreCase(userenteredotp)){
//            verificationstatus.put("status", "failed");
//            verificationstatus.put("message", "OTP does not match, please try again...");
//            return verificationstatus;
//        }
//
//        verificationstatus.put("status", "success");
//
//        if(purpose.equalsIgnoreCase("forgotpassword")){
//            verificationstatus.put("message", "");
//        }else if(purpose.equalsIgnoreCase("resetpassword")){
//            verificationstatus.put("message", "");
//        }else if(purpose.equalsIgnoreCase("forgotuserid")){
//            verificationstatus.put("message", "");
//        }

//        return verificationstatus;
    }

    @Async
    private void processPurpose(String purpose, String destinationEmail, HttpSession session){
        switch(purpose){
            case "tosenduserid": emailService.sendEmail(destinationEmail, "FarmDregs - Your USERID recovered successfully", "This is your current USERID: " + session.getAttribute("recoveredresource")); break;
            case "tosendpassword": emailService.sendEmail(destinationEmail, "FarmDregs - Your PASSWORD recovered successfully", "This is your current PASSWORD: " + session.getAttribute("recoveredresource")); break;
            default: System.err.println("Invalid purpose: "+purpose);
        }
        session.removeAttribute("recoveredresource");
        session.invalidate();//the user starts a new session by logging in with new credentials
    }

}


