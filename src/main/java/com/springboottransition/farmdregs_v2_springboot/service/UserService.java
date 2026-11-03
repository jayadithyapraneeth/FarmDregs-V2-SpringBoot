package com.springboottransition.farmdregs_v2_springboot.service;

import com.springboottransition.farmdregs_v2_springboot.dto.BuyerProfileUpdateDTO;
import com.springboottransition.farmdregs_v2_springboot.dto.FarmerProfileUpdateDTO;
import com.springboottransition.farmdregs_v2_springboot.entity.BuyerDetails;
import com.springboottransition.farmdregs_v2_springboot.entity.FarmerDetails;
import com.springboottransition.farmdregs_v2_springboot.repository.BuyerDetailsRepository;
import com.springboottransition.farmdregs_v2_springboot.repository.FarmerDetailsRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;

@Service
public class UserService {

    @Autowired private FarmerDetailsRepository farmerDetailsRepo;
    @Autowired private BuyerDetailsRepository buyerDetailsRepo;

    public byte[] getFarmerProfilePicture(String farmerId) {
        return farmerDetailsRepo.findProfilePictureByFarmerId(farmerId).orElse(new byte[0]);
    }

    @Transactional
    public void updateProfilePicture(String farmerId, MultipartFile profilePic) throws IOException {
        FarmerDetails farmer = farmerDetailsRepo.findById(farmerId)
                .orElseThrow(() -> new IllegalArgumentException("Farmer not found: " + farmerId));

        if (profilePic != null && !profilePic.isEmpty()) {
            farmer.setProfilePicture(profilePic.getBytes());
            farmerDetailsRepo.saveAndFlush(farmer);
        }
    }

    @Transactional
    public int updateFarmerProfile(FarmerProfileUpdateDTO newDetailsDTO, String farmerId) throws IOException {
        FarmerDetails farmer = farmerDetailsRepo.findById(farmerId)
                .orElseThrow(() -> new IllegalArgumentException("Farmer not found: " + farmerId));

        String fullname = newDetailsDTO.getFullName();
        String emailid = newDetailsDTO.getEmailId();
        BigDecimal phoneno = newDetailsDTO.getPhoneNo();
        String address = newDetailsDTO.getFarmerAddress();
        byte[] profilepicture = newDetailsDTO.getProfilePicture();

        if(fullname != null)
            farmer.setFullName(fullname);

        if(emailid != null)
            farmer.setEmailId(emailid);

        if(phoneno != null)
            farmer.setPhoneNo(phoneno);

        if(address != null)
            farmer.setFarmerAddress(address);

        if(profilepicture != null && profilepicture.length > 0)
            farmer.setProfilePicture(profilepicture);



        try {
            farmerDetailsRepo.saveAndFlush(farmer);//the row will be updated automatically, not inserted
            return 1;
        } catch (DataIntegrityViolationException dive) {
            System.err.println("Database constraint or trigger validation failed: " + dive.getMessage());
            return 0; // Return 0 safely without crashing the server
        } catch (Exception e) {
            System.err.println("Unexpected repository exception encountered: " + e.getMessage());
            return 0;
        }
    }

    @Transactional
    public int updateBuyerProfile(BuyerProfileUpdateDTO newDetails, String buyerId) throws IOException {
        BuyerDetails buyer = buyerDetailsRepo.findById(buyerId)
                .orElseThrow(() -> new IllegalArgumentException("Farmer not found: " + buyerId));

        String industryname = newDetails.getIndustryname();
        String industrytype = newDetails.getIndustrytype();
        String emailid = newDetails.getEmail();
        BigDecimal phoneno = newDetails.getPhone();
        String address = newDetails.getAddress();

        if(industryname != null) buyer.setIndustryName(industryname);
        if(industrytype != null) buyer.setIndustryType(industrytype);
        if(emailid != null) buyer.setEmailId(emailid);
        if(phoneno != null) buyer.setContactNo(phoneno);
        if(address != null) buyer.setIndustryAddress(address);

        try{
            buyerDetailsRepo.saveAndFlush(buyer);
            return 1;
        }catch(Exception e){
            System.err.println("unexpected DB error encountered: "+e.getMessage());
            return 0;
        }
    }

}
