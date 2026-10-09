package com.springboottransition.farmdregs_v2_springboot.dto;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public class NewProductDTO {
    private String cropwastename;
    private Integer noofunitsregistering;
    private Integer priceperunit;
    private String productdescription;
    private String productcategory;
    private String farmerid;
    private MultipartFile productimage;

    public String getCropwastename() {
        return cropwastename;
    }public void setCropwastename(String cropwastename) {
        this.cropwastename = cropwastename;
    }

    public Integer getNoofunitsregistering() {
        return noofunitsregistering;
    }public void setNoofunitsregistering(Integer noofunitsregistering) {
        this.noofunitsregistering = noofunitsregistering;
    }

    public Integer getPriceperunit() {
        return priceperunit;
    }public void setPriceperunit(Integer priceperunit) {
        this.priceperunit = priceperunit;
    }

    public String getProductdescription() {
        return productdescription;
    }public void setProductdescription(String productdescription) {
        this.productdescription = productdescription;
    }

    public String getProductcategory() {
        return productcategory;
    }public void setProductcategory(String productcategory) {
        this.productcategory = productcategory;
    }

    public String getFarmerId() {
        return farmerid;
    }public void setFarmerId(String farmerid) {
        this.farmerid = farmerid;
    }


    public byte[] getProductImage() throws IOException {
        return this.productimage.getBytes();
    }public void setProductimage(MultipartFile productimage) {
        this.productimage = productimage;
    }
}