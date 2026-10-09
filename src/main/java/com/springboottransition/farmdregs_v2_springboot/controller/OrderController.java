package com.springboottransition.farmdregs_v2_springboot.controller;

import com.springboottransition.farmdregs_v2_springboot.dto.OrderItemDTO;
import com.springboottransition.farmdregs_v2_springboot.entity.OrderHistory;
import com.springboottransition.farmdregs_v2_springboot.entity.OrderStatus;
import com.springboottransition.farmdregs_v2_springboot.entity.Role;
import com.springboottransition.farmdregs_v2_springboot.service.OrderService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @GetMapping("/buyer")//showing order list for buyer in their orders page and profile page dashboard
    public ResponseEntity<?> getBuyerOrders(HttpSession session) {
        String buyerId = (String) session.getAttribute("userid");
        if (buyerId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }

        List<OrderHistory> orders = orderService.getBuyerOrders(buyerId);

        return ResponseEntity.ok(orders);
    }

    @GetMapping("/farmer")//showing order list for seller in their orders page
    public ResponseEntity<?> getFarmerOrders(HttpSession session) {
        String farmerId = (String) session.getAttribute("userid");
        if (farmerId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }

        List<OrderHistory> orders = orderService.getFarmerOrders(farmerId);

        return ResponseEntity.ok(orders);
    }

    @PostMapping("/place")//placing a new order
    public ResponseEntity<?> placeOrder(@RequestParam(required = false) String deliveryAddress, @RequestBody List<OrderItemDTO> items, HttpSession session) {
        String buyerId = (String) session.getAttribute("userid");
        if (buyerId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }

        String orderId = orderService.placeOrder(buyerId, deliveryAddress, items);

        return ResponseEntity.ok(Map.of("status", "success", "orderId", orderId));
    }

    //this endpoint will not be used in the current implementation of the project
    @PutMapping("/status")//status update is an administration level manual-request, used by logistics handlers
    public ResponseEntity<?> updateOrderStatus(@RequestParam String orderId, @RequestParam String cropId, @RequestParam OrderStatus status, HttpSession session) {
        String sellerId = (String) session.getAttribute("userid");
        if (sellerId == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Unauthorized"));
        }

        boolean updateStatus = orderService.updateOrderStatus(orderId, sellerId, cropId, status);
        if(updateStatus)
            return ResponseEntity.ok(Map.of("status", "success", "message", "Order status updated to " + status));
        else
            return ResponseEntity.ok(Map.of("status", "failed", "message", "Order status not updated, try again"));
    }

    @PostMapping(value = "/cancel", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)// a single orderid includes multiple products
    public ResponseEntity<?> cancelOrder(@RequestParam("orderid") String orderId, @RequestParam("cancelledBy") Role cancelledBy, @RequestParam("reason") String reason, HttpSession session){

        String userId = (String) session.getAttribute("userid");
        if(userId != null){
            orderService.cancelOrder(orderId, cancelledBy, reason);
            return ResponseEntity.ok(Map.of("status", "successful"));
        }else{
            return ResponseEntity.internalServerError().body(Map.of("status", "unsuccessful"));
        }

    }

}
