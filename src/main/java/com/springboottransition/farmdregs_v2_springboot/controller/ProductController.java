package com.springboottransition.farmdregs_v2_springboot.controller;

import com.springboottransition.farmdregs_v2_springboot.dto.EditItemDTO;
import com.springboottransition.farmdregs_v2_springboot.dto.NewProductDTO;
import com.springboottransition.farmdregs_v2_springboot.entity.InventoryDetails;
import com.springboottransition.farmdregs_v2_springboot.repository.ExistingProductDTOProjection;
import com.springboottransition.farmdregs_v2_springboot.repository.FarmerCropJunctionRepository;
import com.springboottransition.farmdregs_v2_springboot.repository.FarmerProductDetailProjection;
import com.springboottransition.farmdregs_v2_springboot.service.ProductService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired private ProductService productService;
    @Autowired private FarmerCropJunctionRepository farmerCropRepo;

    @GetMapping("/catalog")//existing products display for buyers
    public ResponseEntity<List<InventoryDetails>> getProductCatalog() {//the JS should handle the list
        return ResponseEntity.ok(productService.getAllInventoryProducts());
    }

//    @GetMapping("/price-range/{cropId}")
//    public ResponseEntity<PriceRangeProjection> getPriceRange(@PathVariable String cropId) {
//        return ResponseEntity.ok(productService.getPriceRange(cropId));
//    }

    @GetMapping("/farmers/{cropId}")//all farmers supplying a specific cropId
    public ResponseEntity<List<FarmerProductDetailProjection>> getSupplyingFarmers(@PathVariable String cropId) {
        return ResponseEntity.ok(productService.getSupplyingFarmers(cropId));
    }


    @GetMapping("/product-management")//existing products display for farmers to manage the products
    public ResponseEntity<?> manageProducts(HttpSession session) {
        String userId = (String) session.getAttribute("userid");
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized access"));
        }
        List<ExistingProductDTOProjection> products = productService.getFarmerProducts(userId);
        return ResponseEntity.ok(products);
    }

    @GetMapping("/image/{cropId}")
    public ResponseEntity<byte[]> getProductImage(@PathVariable String cropId) {
        byte[] imageBytes = productService.getProductImage(cropId);
        if (imageBytes == null || imageBytes.length == 0) {
            return ResponseEntity.notFound().build();
        }
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.IMAGE_JPEG);
        return new ResponseEntity<>(imageBytes, headers, HttpStatus.OK);
    }

    @GetMapping("/image/farmer/{cropId}/{farmerId}")
    public ResponseEntity<byte[]> getFarmerProductImage(@PathVariable String cropId, @PathVariable String farmerId) {
        byte[] imageBytes = productService.getFarmerProductImage(cropId, farmerId);
        if (imageBytes == null || imageBytes.length == 0) {
            return ResponseEntity.notFound().build();
        }
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.IMAGE_JPEG);
        return new ResponseEntity<>(imageBytes, headers, HttpStatus.OK);
    }


    @PostMapping(value = "/save-with-image", consumes = "multipart/form-data")//adding new product by seller(farmer), should only place the url inside the double quotes within value="" statement
    public ResponseEntity<?> saveNewProduct(@ModelAttribute NewProductDTO cropJunction, HttpSession session) {//as FarmerCropJunction entity has "productimage" column, we can bypass manual parameter distribution
        String userId = (String) session.getAttribute("userid");
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized access"));
        }

        System.out.println("New product");
        cropJunction.setFarmerid(userId);//the FarmerCropJunction entity contains all the parameters, but FarmerId needs to be fed manually as it is an Embedded ID
        boolean status = productService.addOrUpdateFarmerCrop(cropJunction);
        if(status){
            return ResponseEntity.ok(Map.of("status", "success", "message", "Product saved successfully"));
        }else{
            return ResponseEntity.ok(Map.of("status", "failed", "message", "Product not saved, please try again"));
        }

    }

    @PutMapping("/edit-product")
    public ResponseEntity<?> editProduct(@RequestBody EditItemDTO modificationdetails, HttpSession session){
        String userId = (String) session.getAttribute("userid");
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized access"));
        }

        modificationdetails.setFarmerId(userId);

        System.out.println(modificationdetails.getCropid()+ modificationdetails.getFarmerId()+ modificationdetails.getNoofunitsavailable()+ modificationdetails.getPriceperunit());

        boolean editStatus = productService.addOrUpdateFarmerCrop(modificationdetails);//cropid is embedded inside the DTO

        return ResponseEntity.ok(Map.of("status", editStatus, "message", editStatus ? "Product listing edited successfully" : "Product listing not edited successfully"));

    }

    @DeleteMapping("/delete/{cropId}")//farmer deleting a listing from their profile
    public ResponseEntity<?> deleteProduct(@PathVariable String cropId, HttpSession session) {
        String userId = (String) session.getAttribute("userid");
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized access"));
        }
        boolean status = productService.deleteFarmerCrop(cropId, userId);

        System.out.println("product deletion status: "+ status);

        return ResponseEntity.ok(Map.of("status", status, "message", status?"Product deleted successfully":"Product deletion failed"));
    }

    @GetMapping("/regions")
    public ResponseEntity<List<String>> getDistinctRegions(){
        return ResponseEntity.ok(productService.getAvailableRegions());
    }

}