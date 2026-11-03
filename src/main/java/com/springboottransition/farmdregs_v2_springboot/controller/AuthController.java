package com.springboottransition.farmdregs_v2_springboot.controller;

import com.springboottransition.farmdregs_v2_springboot.dto.LoginRequestDTO;
import com.springboottransition.farmdregs_v2_springboot.dto.LoginResponseDTO;

import com.springboottransition.farmdregs_v2_springboot.service.AuthService;

import com.springboottransition.farmdregs_v2_springboot.service.EmailService;
import com.springboottransition.farmdregs_v2_springboot.service.OTPGenerationService;
import jakarta.servlet.http.HttpSession;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired private AuthService authService;
    @Autowired private OTPGenerationService otpGenerationService;
    @Autowired private EmailService emailService;
    @Autowired private PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequestDTO loginRequest, HttpSession session) {//to complete the project quickly, I have reduced the frontend JS and fetched the raw form fields
        LoginResponseDTO response = authService.authenticate(loginRequest, session);

        System.out.println("response object success: "+response.isSuccess());

        System.out.println(loginRequest.toString());
        System.out.println(loginRequest.getUserid() + loginRequest.getPassword() + loginRequest.getRole());

        if (response != null && response.isSuccess()) {
            session.setAttribute("userid", response.getUserId());
            session.setAttribute("role", response.getRole());
            session.setAttribute("currentusername", response.getFullname());//fullname
            session.setAttribute("loginstatus", "alive");
            System.out.println("login successful");
            return ResponseEntity.ok(Map.of("status", "success"));
        } else {
            System.err.println("login failed");
            return ResponseEntity.status(401).body(Map.of("status", "failed"));
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout(HttpSession session) {
        authService.logout(session);
        return ResponseEntity.ok("{\"status\":\"success\",\"message\":\"Logged out successfully\"}");
    }

    @PostMapping("/forgot-userid")
    public ResponseEntity<?> forgotUserId(@RequestBody Map<String, String> payload, HttpSession session) {
        String email = payload.get("email");
        String password = payload.get("password");
        String role = payload.get("role");

        String found = authService.processForgotUserId(email, password, role);

        if(found == null) {
            return ResponseEntity.ok(Map.of("status", "userid_notfound"));
        }

        String otp = otpGenerationService.getOtp("forgotuserid" + System.currentTimeMillis());

        session.setAttribute(email,otp);//emailId acts as unique identity for the user until the recovery process completes and also used to send the recovered userid
        session.setAttribute("recoveredresource", found);
        emailService.sendEmail(email, "FarmDregs - User ID Recovery OTP", "Your identity verification OTP is: " + otp);
        return ResponseEntity.ok(Map.of("status", "userid_found"));
    }

    @PostMapping("/forgot-password")//here the purpose is to reset password by a cause/situation, not by intention
    public ResponseEntity<?> forgotPassword(@RequestBody Map<String, String> payload, HttpSession session) {
        String email = payload.get("email");
        String userId = payload.get("userid");
        String role = payload.get("role");

        boolean found = authService.processForgotPassword(email, userId,role);

        if(!found){
            return ResponseEntity.ok(Map.of("status", "userid_notfound"));
        }

//        String otp = otpGenerationService.getOtp("forgotpassword" + System.currentTimeMillis());
//
//        session.setAttribute(email,otp);//emailId acts as unique identity for the user until the recovery process completes and also used to send the recovered userid
//        session.setAttribute("userid", userId);
//        System.out.println("mail address at authcontroller: "+email);
//        System.out.println("trimmed mail address at authcontroller: "+ email.trim());
//        emailService.sendEmail(email.trim(), "FarmDregs - PASSWORD Recovery OTP", "Your identity verification OTP is: " + otp);
        return ResponseEntity.ok(Map.of("status", "userid_found"));
    }

    @PostMapping("/reset-password")//here the purpose is to set up new password by intention
    public ResponseEntity<?> newPasswordSetup1(@RequestBody Map<String, String> payload, HttpSession session) {
        String email = payload.get("email");
        session.setAttribute("newPassword", passwordEncoder.encode(payload.get("newPassword")));
        String oldPassword = payload.get("oldPassword");//if the user unable to pass the old password, they should use forgot password service
        String role = payload.get("role");

        int found = authService.processResetPassword(email, oldPassword, role);

        if(found == 0){
            session.removeAttribute("newPassword");
            return ResponseEntity.ok(Map.of("status", "email_notfound"));
        }else if(found == -1){
            session.removeAttribute("newPassword");
            return ResponseEntity.ok(Map.of("status", "oldpassword_incorrect"));
        }

        String otp = otpGenerationService.getOtp("forgotpassword" + System.currentTimeMillis());

        session.setAttribute("role", role);
        session.setAttribute(email,otp);//emailId acts as unique identity for the user until the recovery process completes and also used to send the recovered userid
        emailService.sendEmail(email, "FarmDregs - PASSWORD Reset OTP", "Your identity verification OTP is: " + otp);

        return ResponseEntity.ok(Map.of("status", "email_found"));
    }

    @PostMapping("/reset-password-normal")//here the purpose is to set up new password when the user forgets old password
    public ResponseEntity<?> newPasswordSetup2(@RequestBody Map<String, String> payload, HttpSession session) {
        String email = payload.get("email");
        session.setAttribute("newPassword", passwordEncoder.encode(payload.get("newPassword")));
        String role = payload.get("role");

        String otp = otpGenerationService.getOtp("forgotpassword" + System.currentTimeMillis());

        session.setAttribute("role", role);
        session.setAttribute(email,otp);//emailId acts as unique identity for the user until the recovery process completes and also used to send the recovered userid
        emailService.sendEmail(email, "FarmDregs - PASSWORD Recovery OTP", "Your identity verification OTP is: " + otp);

        return ResponseEntity.ok(Map.of("status", "password_saved"));
    }

    @PostMapping("/verify-otp")
    public ResponseEntity<?> verifyOtp(@RequestBody Map<String, String> otpPayload, HttpSession session){

        boolean verificationstatus = authService.verifyOTP(otpPayload, session);//we are using this service to process three types of requests, so we can't put all the response logic in the @Restcontroller

        if(verificationstatus){
            return ResponseEntity.ok(200);//Map.of("verified", verificationstatus.get("status"), "message", verificationstatus.get("message")));
        }else{
            return ResponseEntity.badRequest().build();//Map.of("verified", verificationstatus.get("status"), "message", verificationstatus.get("message")));
        }

    }

}
