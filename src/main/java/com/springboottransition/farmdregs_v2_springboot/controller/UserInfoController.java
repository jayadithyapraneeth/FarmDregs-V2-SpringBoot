package com.springboottransition.farmdregs_v2_springboot.controller;

import com.springboottransition.farmdregs_v2_springboot.dto.BuyerProfileUpdateDTO;
import com.springboottransition.farmdregs_v2_springboot.dto.FarmerProfileUpdateDTO;
import com.springboottransition.farmdregs_v2_springboot.repository.BuyerDetailsRepository;
import com.springboottransition.farmdregs_v2_springboot.repository.FarmerDetailsRepository;
import jakarta.servlet.http.HttpSession;

import com.springboottransition.farmdregs_v2_springboot.service.UserService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;


@RestController
@RequestMapping("/api/user")
public class UserInfoController {

    @Autowired private UserService userService;
    @Autowired private BuyerDetailsRepository buyerDetailsRepository;
    @Autowired private FarmerDetailsRepository farmerDetailsRepo;

    @GetMapping("/current") //current user info stored in the session attributes
    public ResponseEntity<?> getCurrentUserInfo(HttpSession session) {
        String userId = (String) session.getAttribute("userid");
        String role = (String) session.getAttribute("role");
        String username = (String) session.getAttribute("currentusername");
        String loginStatus = (String) session.getAttribute("loginstatus");

        if (userId == null){
            return ResponseEntity.status(401).body("401 error: The guest user have limited access only");
        } else if("died".equalsIgnoreCase(loginStatus)) {
            return ResponseEntity.status(401).body(Map.of("error", "Session expired or invalid"));
        }

        Map<String, String> userInfo = new HashMap<>();
        userInfo.put("userid", userId);
        userInfo.put("role", role);
        userInfo.put("currentusername", username);
        userInfo.put("loginstatus", loginStatus);

        if ("buyer".equalsIgnoreCase(role)) {
            buyerDetailsRepository.findById(userId).ifPresent(b -> {
                //the activeorders/pendingorders data will be fetched by BuyersHomepage.html dynamically
                userInfo.put("industryname", b.getIndustryName());
                userInfo.put("industrytype", b.getIndustryType());
                userInfo.put("contactpersonname", b.getContactPersonName());
                userInfo.put("phone", String.valueOf(b.getContactNo()));
                userInfo.put("address", b.getIndustryAddress());
                userInfo.put("email", b.getEmailId());
            });
        } else if ("seller".equalsIgnoreCase(role)) {
            farmerDetailsRepo.findById(userId).ifPresent(f -> {
                userInfo.put("fullname", f.getFullName());
                userInfo.put("location", f.getFarmerAddress());
                userInfo.put("phone", String.valueOf(f.getPhoneNo()));
                userInfo.put("email", f.getEmailId());
                userInfo.put("dateregistered", f.getDateRegistered().toString());//account opening date
            });
        }

        return ResponseEntity.ok(userInfo);
    }

    @GetMapping("/profile-picture/{userid}")
    public ResponseEntity<byte[]> getProfilePicture(@PathVariable String userid) {
        byte[] imageBytes = userService.getFarmerProfilePicture(userid);
        if (imageBytes == null || imageBytes.length == 0) {
            return ResponseEntity.notFound().build();
        }
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.IMAGE_JPEG);
        //return ResponseEntity.ok().body(imageBytes);
        return new ResponseEntity<>(imageBytes, headers, HttpStatus.OK);
    }


    @PutMapping("/buyer-profileupdate")
    public ResponseEntity<?> updateBuyerProfile(@RequestBody BuyerProfileUpdateDTO newDetailsDTO, HttpSession session){
        String buyerId = (String) session.getAttribute("userid");
        if(buyerId != null && newDetailsDTO != null){
            try {

                int updateStatus = userService.updateBuyerProfile(newDetailsDTO, buyerId);//upon successful update operation, 1 will be returned

                if (updateStatus == 1) {
                    return ResponseEntity.ok(Map.of("status", "successful"));//request processed successfully
                } else {
                    System.out.println("Profile update unsuccessful");
                    return ResponseEntity.internalServerError().body(Map.of("status", "unsuccessful"));//server side error
                }
            }catch(Exception e){
                e.printStackTrace();
                return ResponseEntity.internalServerError().body(Map.of("status", "unsuccessful"));
            }
        }else{
            return ResponseEntity.badRequest().body(Map.of("status", "new details not found in the request"));//clientside error
        }

    }

    @PutMapping(value="/farmer-profileupdate/", consumes = "multipart/form-data")
    public ResponseEntity<?> updateFarmerProfile(@ModelAttribute FarmerProfileUpdateDTO newDetailsDTO, HttpSession session){
        String farmerId = (String) session.getAttribute("userid");

        if (farmerId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized access"));
        }
        if(newDetailsDTO == null) {
            return ResponseEntity.badRequest().body(Map.of("status", "new details not found in the request"));//clientside error
        }

        try {

            int updateStatus = userService.updateFarmerProfile(newDetailsDTO,farmerId);//upon successful update operation, 1 will be returned

            //if(file != null)
              //  userService.updateProfilePicture(farmerId, file);

            if(updateStatus == 1){
                return ResponseEntity.ok(Map.of("status", "successful"));//request processed successfully
            }else{
                System.err.println("Profile update unsuccessful");
                return ResponseEntity.ok(Map.of("status", "failure"));//server side error
            }

        } catch (Exception e) {
            System.err.println("Error updating the profile: "+e.getMessage());
            return ResponseEntity.badRequest().body(Map.of("error", "Update failed: " + e.getMessage()));
        }
    }

}
