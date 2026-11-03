package com.springboottransition.farmdregs_v2_springboot.service;

import com.springboottransition.farmdregs_v2_springboot.dto.EditItemDTO;
import com.springboottransition.farmdregs_v2_springboot.dto.NewProductDTO;
import com.springboottransition.farmdregs_v2_springboot.entity.FarmerCropJunction;
import com.springboottransition.farmdregs_v2_springboot.entity.FarmerCropJunctionId;
import com.springboottransition.farmdregs_v2_springboot.entity.InventoryDetails;
import com.springboottransition.farmdregs_v2_springboot.repository.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class ProductService {
    @Autowired private FarmerCropJunctionRepository farmerCropRepo;
    @Autowired private InventoryDetailsRepository inventoryRepo;

    @PersistenceContext
    private EntityManager entityManager;

    public List<InventoryDetails> getAllInventoryProducts() {
        return inventoryRepo.findAll();
    }

    public PriceRangeProjection getPriceRange(String cropId) {
        return farmerCropRepo.findPriceRangeByCropId(cropId);
    }

    public List<ExistingProductDTOProjection> getFarmerProducts(String farmerId) {
        return farmerCropRepo.findFarmerProductsWithCategory(farmerId);
    }

    public List<FarmerProductDetailProjection> getSupplyingFarmers(String cropId) {
        return farmerCropRepo.findFarmerDetailsByCropId(cropId);
    }

    public byte[] getProductImage(String cropId) {
        Optional<byte[]> imgOpt = inventoryRepo.findProductImageByCropId(cropId);
        if (imgOpt.isPresent() && imgOpt.get() != null && imgOpt.get().length > 0) {
            return imgOpt.get();
        }
        // Fallback to any farmer offering this crop to retrieve the image from their product listing
        imgOpt = farmerCropRepo.findProductImageByCropId(cropId);
        return imgOpt.orElse(new byte[0]);
    }

    public byte[] getFarmerProductImage(String cropId, String farmerId) {
        return farmerCropRepo.findProductImageByCropIdAndFarmerId(cropId, farmerId)
                .orElse(new byte[0]);
    }

    @Transactional//for adding a new product
    public boolean addOrUpdateFarmerCrop(NewProductDTO newProductDTO) {//this is an overloaded method

        FarmerCropJunctionId id = new FarmerCropJunctionId(newProductDTO.getCropwastename(), newProductDTO.getFarmerid());//(cropid, farmerid)

        FarmerCropJunction crop = farmerCropRepo.findById(id).orElse(new FarmerCropJunction());

        crop.setId(id);
        crop.setNoOfUnitsAvailable(newProductDTO.getNoofunitsregistering());
        crop.setPricePerUnit(newProductDTO.getPriceperunit());
        crop.setProductDescription(newProductDTO.getProductdescription());

        byte[] imageFile;

        try{
            imageFile = newProductDTO.getProductImage();
            if (imageFile != null && imageFile.length > 0) {
                crop.setProductImage(imageFile);
            }
        }catch(IOException ioe){
            System.err.println(ioe.getMessage());
        }

        try {
            farmerCropRepo.saveAndFlush(crop);//the triggers associated with FarmerCropJunction entity will update/insert the InventoryDetails entity
            entityManager.clear();//cache cleared completely so that immediate changes made by triggers will not cause any database inconsistencies
            return true;
        }catch(Exception e){
            System.err.println("Unexpected DB error: "+e.getMessage());
            return false;
        }
    }

    @Transactional//for updating a product
    public boolean addOrUpdateFarmerCrop( EditItemDTO modificationdetails){//this is an overloaded method
        FarmerCropJunctionId id = new FarmerCropJunctionId(modificationdetails.getCropid(), modificationdetails.getFarmerId());//(cropid, farmerid)

        int updatestatus = farmerCropRepo.updateStockAndPrice(modificationdetails.getCropid(), modificationdetails.getFarmerId(), modificationdetails.getNoofunitsavailable(), modificationdetails.getPriceperunit());

        System.out.println("update status: "+updatestatus+" crop id: "+modificationdetails.getCropid());

//        byte[] imageFile;
//
//        try{
//            imageFile = modificationdetails.getProductImage();
//            if (imageFile != null && imageFile.length > 0) {
//                crop.setProductImage(imageFile);
//            }
//        }catch(IOException ioe){
//            System.out.println(ioe.getMessage());
//        }
        if(updatestatus > 0){
            entityManager.clear();//cache cleared completely so that immediate changes made by triggers will not cause any database inconsistencies
            return true;
        }else{
            return false;
        }


    }

    @Transactional
    public boolean deleteFarmerCrop(String cropId, String farmerId) {
        //FarmerCropJunctionId id = new FarmerCropJunctionId(cropId, farmerId);//fetching the row with both cropid and farmerid
        try {
            int result;
            System.out.println("Product service: "+cropId+farmerId);
            result = farmerCropRepo.deleteByCropIdAndFarmerId(cropId, farmerId);//deleting the row by using the composite primary key or embedded keys
            return result > 0;
        }catch(Exception e){
            System.out.println(e.getMessage());
            return false;
        }finally{
            entityManager.clear();
        }
    }

    public List<String> getAvailableRegions() {
        try {
            return farmerCropRepo.findDistinctFarmerLocations();
        }catch(Exception e){
            System.err.println("unexpected error occured: "+e.getMessage());
            return new ArrayList<String>();
        }
    }
}
