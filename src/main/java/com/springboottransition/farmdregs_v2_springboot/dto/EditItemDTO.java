package com.springboottransition.farmdregs_v2_springboot.dto;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

public class EditItemDTO {
    private String cropid;
    private Integer priceperunit;
    private String farmerid;
    private Integer noofunitsavailable;
    //private MultipartFile productimage;

    public String getCropId() {
        return cropid;
    }public void setCropId(String cropid) {
        this.cropid = cropid;
    }

    public Integer getNoofunitsavailable() {
        return noofunitsavailable;
    }public void setNoofunitsregistering(Integer noofunitsavailable) {
        this.noofunitsavailable = noofunitsavailable;
    }

    public Integer getPriceperunit() {
        return priceperunit;
    }public void setPriceperunit(Integer priceperunit) {
        this.priceperunit = priceperunit;
    }

    public String getFarmerId() {
        return farmerid;
    }public void setFarmerId(String farmerid) {
        this.farmerid = farmerid;
    }

//    public byte[] getProductImage() throws IOException {
//        return this.productimage.getBytes();
//    }public void setProductimage(MultipartFile productimage) {
//        this.productimage = productimage;
//    }
}