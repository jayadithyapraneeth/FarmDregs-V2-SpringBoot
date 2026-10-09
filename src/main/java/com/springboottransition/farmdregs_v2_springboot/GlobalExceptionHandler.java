package com.springboottransition.farmdregs_v2_springboot;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler{
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<?> handleInventoryCrash() {//will be called by Spring Boot asynchronously
        // almost always,this exception will be occurred by the DB at order processing stage, because someone else might have bought the stock first with milliseconds of gap!
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", "OUT_OF_STOCK", "message", "Transaction rejected. Insufficient stock available!"));
    }

}
