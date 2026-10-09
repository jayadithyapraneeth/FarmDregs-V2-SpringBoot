package com.springboottransition.farmdregs_v2_springboot.service;

import com.springboottransition.farmdregs_v2_springboot.entity.*;

import com.springboottransition.farmdregs_v2_springboot.repository.*;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

@Service
public class RegistrationService {

    //until email verification through OTP is done
    @Autowired private TemporaryRegistrationBuyerRepository tempBuyerRepo;
    @Autowired private TemporaryRegistrationFarmerRepository tempFarmerRepo;
    //after email verification is successful
    @Autowired private BuyerDetailsRepository buyerDetailsRepo;
    @Autowired private FarmerDetailsRepository farmerDetailsRepo;
    @Autowired private LoginCredentialsRepository loginRepo;
    @Autowired private PasswordEncoder passwordEncoder;
    //email service class to send email to the user
    @Autowired private EmailService emailService;
    @Autowired private OTPGenerationService otpService = new OTPGenerationService();

    @Transactional
    public String registerTemporaryBuyer(TemporaryRegistrationBuyer buyer){
        String regToken = UUID.randomUUID().toString();
        buyer.setRegToken(regToken);
        String otp = otpService.getOtp(regToken);
        buyer.setOtp(otp);
        tempBuyerRepo.saveAndFlush(buyer);
        emailService.sendEmail(buyer.getEmailId(), "Verification Code from FarmDregs", "Your email verification OTP code is: " + otp);
        return regToken;//session data should be handled by the controllers only
    }

    @Transactional
    public String registerTemporaryFarmer(TemporaryRegistrationFarmer farmer) {
        String regToken = UUID.randomUUID().toString();
        farmer.setRegToken(regToken); String otp = otpService.getOtp(regToken);
        farmer.setOtp(otp);
        tempFarmerRepo.saveAndFlush(farmer);
        emailService.sendEmail(farmer.getEmailId(), "Verification Code from FarmDregs", "Your email verification OTP code is: " + otp);
        return regToken;//session data should be handled by the controllers only
    }

    @Transactional
    public boolean verifyBuyerOtpAndFinalize(String regToken, String userOtp) {//finalizing the credentials after verifying the otp
        Optional<TemporaryRegistrationBuyer> tempOpt = tempBuyerRepo.findById(regToken);

        if(tempOpt.isEmpty())//better than .isPresent()
            return false;

        TemporaryRegistrationBuyer temp = tempOpt.get();
        if (!temp.getOtp().equals(userOtp))
            return false;

        String buyerId = "BUYER_" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();

        BuyerDetails buyer = new BuyerDetails();
        buyer.setBuyerId(buyerId);
        buyer.setIndustryName(temp.getIndustryName());
        buyer.setIndustryId(temp.getIndustryId());
        buyer.setContactNo(temp.getContactNo());
        buyer.setEmailId(temp.getEmailId());
        buyer.setIndustryAddress(temp.getIndustryAddress());
        buyer.setIndustryType(temp.getIndustryType());
        buyer.setDateRegistered(LocalDateTime.now());

        try {
            buyerDetailsRepo.saveAndFlush(buyer);

            LoginCredentials credentials = new LoginCredentials(buyerId, passwordEncoder.encode(temp.getIndustryPassword()), Role.buyer);
            loginRepo.saveAndFlush(credentials);

            tempBuyerRepo.delete(temp);
            emailService.sendEmail(temp.getEmailId(), "Your FarmDregs Buyer ID", "Your registration is complete! Your Buyer ID is: " + buyerId);
            return true;
        }catch(Exception e){
            System.err.println("Unexpected database error encountered: "+ e.getMessage());
            return false;
        }

    }

    @Transactional
    public boolean verifyFarmerOtpAndFinalize(String regToken, String userOtp) {
        Optional<TemporaryRegistrationFarmer> tempOpt = tempFarmerRepo.findById(regToken);
        if (tempOpt.isEmpty()) return false;

        TemporaryRegistrationFarmer temp = tempOpt.get();
        if (!temp.getOtp().equals(userOtp)) return false;

        FarmerDetails farmer = new FarmerDetails();
        farmer.setFarmerId(temp.getFarmerId());
        farmer.setFullName(temp.getFullName());
        farmer.setPhoneNo(temp.getPhone());
        farmer.setEmailId(temp.getEmailId());
        farmer.setFarmerAddress(temp.getAddress());
        farmer.setDateRegistered(LocalDateTime.now());

        try {
            farmerDetailsRepo.saveAndFlush(farmer);

            LoginCredentials credentials = new LoginCredentials(temp.getFarmerId(), passwordEncoder.encode(temp.getFarmerPassword()), Role.seller);
            loginRepo.saveAndFlush(credentials);

            tempFarmerRepo.delete(temp);
            emailService.sendEmail(temp.getEmailId(), "Welcome to FarmDregs", "Your seller account registration has been verified successfully!");
            return true;
        }catch(Exception e){
            System.err.println("Unexpected database error encountered: "+ e.getMessage());
            return false;
        }
    }
}
