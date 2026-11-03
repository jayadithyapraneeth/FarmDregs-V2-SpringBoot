package com.springboottransition.farmdregs_v2_springboot.controller;

import com.springboottransition.farmdregs_v2_springboot.entity.RegistrationStatusMessage;
import com.springboottransition.farmdregs_v2_springboot.entity.TemporaryRegistrationBuyer;
import com.springboottransition.farmdregs_v2_springboot.entity.TemporaryRegistrationFarmer;

import com.springboottransition.farmdregs_v2_springboot.repository.BuyerDetailsRepository;
import com.springboottransition.farmdregs_v2_springboot.repository.FarmerDetailsRepository;
import com.springboottransition.farmdregs_v2_springboot.repository.LoginCredentialsRepository;
import com.springboottransition.farmdregs_v2_springboot.service.RegistrationService;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/registration")
public class RegistrationController {
    @Autowired private RegistrationService registrationService;
    @Autowired private FarmerDetailsRepository farmerDetailsRepository;
    @Autowired private BuyerDetailsRepository buyerDetailsRepository;

    @PostMapping("/buyer")
    public ResponseEntity<?> registerBuyer(@RequestBody TemporaryRegistrationBuyer buyer, HttpSession session) {

        RegistrationStatusMessage existingAccountStatus = checkUserAccountExistenceStatus(buyer.getIndustryId(), buyer.getEmailId(), "buyer");

        if(existingAccountStatus.equals(RegistrationStatusMessage.newAccount)){
        }else if(existingAccountStatus.equals(RegistrationStatusMessage.emailId_already_exists))
            return ResponseEntity.badRequest().body(Map.of("status", "failed", "message", "error: "+ RegistrationStatusMessage.emailId_already_exists).toString());
        else if(existingAccountStatus.equals(RegistrationStatusMessage.userId_already_exists))
            return ResponseEntity.badRequest().body(Map.of("status", "failed", "message", "error: "+ RegistrationStatusMessage.userId_already_exists).toString());

        String token = registrationService.registerTemporaryBuyer(buyer);
        session.setAttribute("regToken", token);//if the session persists, the regToken can be retrieved while verifying the email or phone number
        return ResponseEntity.ok(Map.of("status", "success"));//regToken won't be disclosed to the browser, only session id maintains the registration cycle
    }

    private RegistrationStatusMessage checkUserAccountExistenceStatus(String userId, String emailId, String role) {
        switch (role){
            case "buyer":
                if(buyerDetailsRepository.existsByEmailId(emailId)){
                    return RegistrationStatusMessage.emailId_already_exists;
                }else if(buyerDetailsRepository.existsByBuyerId(userId)){
                    return RegistrationStatusMessage.userId_already_exists;
                }else{
                    return RegistrationStatusMessage.newAccount;
                }
            case "seller":
                if(farmerDetailsRepository.existsByEmailId(emailId)){
                    return RegistrationStatusMessage.emailId_already_exists;
                }else if(farmerDetailsRepository.existsByFarmerId(userId)){
                    return RegistrationStatusMessage.userId_already_exists;
                }else{
                    return RegistrationStatusMessage.newAccount;
                }
            default:
                return RegistrationStatusMessage.unknownError;
        }
    }

    @PostMapping("/seller")
    public ResponseEntity<?> registerSeller(@ModelAttribute TemporaryRegistrationFarmer seller, HttpSession session) {

        RegistrationStatusMessage existingAccountStatus = checkUserAccountExistenceStatus(seller.getFarmerId(), seller.getEmailId(), "seller");

        if(existingAccountStatus.equals(RegistrationStatusMessage.newAccount)){
        }else if(existingAccountStatus.equals(RegistrationStatusMessage.emailId_already_exists))
            return ResponseEntity.badRequest().body(Map.of("status", "failed", "message", "error: "+ RegistrationStatusMessage.emailId_already_exists).toString());
        else if(existingAccountStatus.equals(RegistrationStatusMessage.userId_already_exists))
            return ResponseEntity.badRequest().body(Map.of("status", "failed", "message", "error: "+ RegistrationStatusMessage.userId_already_exists).toString());

        String token = registrationService.registerTemporaryFarmer(seller);
        session.setAttribute("regToken", token);//if the session persists, the regToken can be retrieved while verifying the email or phone number
        return ResponseEntity.ok(Map.of("status", "success"));//regToken won't be disclosed to the browser, only session id maintains the registration cycle
    }

    @PostMapping("/verify-buyer-otp")
    public ResponseEntity<?> verifyBuyerOtp(@RequestParam Map<String, String> otp, HttpSession session) {
        if(session.getAttribute("regToken") == null){//if the regToken is null, then the must be in a broken session or a malicious user might be accessing this url
            return ResponseEntity.badRequest().body(Map.of("verified", false, "message", "Invalid session, registration token not found. Please try registering again...!"));
        }

        String regToken = (String) session.getAttribute("regToken");

        boolean verified = registrationService.verifyBuyerOtpAndFinalize(regToken, otp.get("code"));
        if (verified) {
            return ResponseEntity.ok(Map.of("verified", true, "message", "Buyer account verified and created."));
        } else {
            return ResponseEntity.badRequest().body(Map.of("verified", false, "message", "Invalid OTP or registration token."));
        }
    }

    @PostMapping("/verify-seller-otp")
    public ResponseEntity<?> verifySellerOtp(@RequestParam Map<String,String> otp, HttpSession session) {
        if(session.getAttribute("regToken") == null){//if the regToken is null, then the must be in a broken session or a malicious user might be accessing this url
            return ResponseEntity.badRequest().body(Map.of("verified", false, "message", "Invalid session, registration token not found. Please try registering again...!"));
        }

        String regToken = (String) session.getAttribute("regToken");

        boolean verified = registrationService.verifyFarmerOtpAndFinalize(regToken, otp.get("code"));
        if (verified) {
            return ResponseEntity.ok(Map.of("verified", true, "message", "Farmer account verified and created."));
        } else {
            return ResponseEntity.badRequest().body(Map.of("verified", false, "message", "Invalid OTP or registration token."));
        }
    }

}
