package com.springboottransition.farmdregs_v2_springboot.service;

import com.springboottransition.farmdregs_v2_springboot.dto.OrderEmailDTO;
import com.springboottransition.farmdregs_v2_springboot.dto.OrderItemDTO;

import com.springboottransition.farmdregs_v2_springboot.entity.*;

import com.springboottransition.farmdregs_v2_springboot.repository.*;

import com.springboottransition.farmdregs_v2_springboot.service.async.SendMailInBackground;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class OrderService {
    @Autowired private OrderHistoryRepository orderHistoryRepo;
    @Autowired private FarmerDetailsRepository farmerDetailsRepo;
    @Autowired private BuyerDetailsRepository buyerDetailsRepo;
    @Autowired private EmailService emailService;

    @Autowired private SendMailInBackground sendMailInBackground;

    @PersistenceContext
    private EntityManager entityManager;

    public List<OrderHistory> getBuyerOrders(String buyerId) {
        return orderHistoryRepo.findByBuyerIdOrderByDateDesc(buyerId);
    }

    public List<OrderHistory> getFarmerOrders(String farmerId) {
        return orderHistoryRepo.findBySellerIdOrderByDateAsc(farmerId);
    }

    @Transactional
    public String placeOrder(String buyerId, String deliveryAddress, List<OrderItemDTO> items) {//only OrderHistory entity will be updated, only after seller respond to the order, the inventory will be updated

        System.out.println("Order service");

        String generatedOrderId = "ORD_" + UUID.randomUUID().toString().substring(0, 10).toUpperCase();
        BuyerDetails buyer = buyerDetailsRepo.findById(buyerId).orElseThrow(() -> new IllegalArgumentException("Buyer not found: " + buyerId));

        Map<String, List<OrderEmailDTO>> emailBody = new HashMap<>();//emailId -> EmailBody

        OrderEmailDTO orderitemdetails;
        StringBuilder orderconfirmationemailbody = new StringBuilder("Dear buyer,\n\nYour new order has placed successfully");
        int othercharges=0;
        List<OrderHistory> batch = new ArrayList<>();

        for (OrderItemDTO item : items) {
            orderitemdetails = new OrderEmailDTO();

            OrderHistoryId id = new OrderHistoryId(generatedOrderId, item.getSellerId(), item.getCropId());
            FarmerDetails farmer = farmerDetailsRepo.findById(item.getSellerId()).orElseThrow(() -> new IllegalArgumentException("Farmer not found: " + item.getSellerId()));

            orderitemdetails.setOrderId(generatedOrderId);
            orderitemdetails.setSellerId(item.getSellerId());
            orderitemdetails.setBuyerId(buyerId);
            orderitemdetails.setCropId(item.getCropId());
            orderitemdetails.setQuantity(item.getQuantity());
            orderitemdetails.setUnitPrice(item.getUnitPrice());

            if(emailBody.containsKey(farmer.getEmailId())){
                emailBody.get(farmer.getEmailId()).add(orderitemdetails);
            }else{
                emailBody.put(farmer.getEmailId(), new ArrayList<>());
                emailBody.get(farmer.getEmailId()).add(orderitemdetails);
            }

            orderconfirmationemailbody.append( "\n Here is the "+item.getCropId()+"order details: " +
                    "\n\t Order Id: " + generatedOrderId +
                    "\n\t Product name: " + item.getCropId() +
                    "\n\t Quantity: "+item.getQuantity()+
                    "\n\t Unit price: "+item.getUnitPrice()+
                    "\n\t Total worth: "+(item.getQuantity()*item.getUnitPrice())+
                    "\n");

            OrderHistory order = new OrderHistory();
            order.setId(id);
            order.setBuyerId(buyerId);
            order.setNoOfUnits(item.getQuantity());//int
            order.setUnitPrice(item.getUnitPrice());//float
            order.setOrderWorthAndTotalPayable( (int) (item.getQuantity() * item.getUnitPrice()), othercharges);//int * float
            order.setFromAddress(farmer.getFarmerAddress());
            order.setToAddress((deliveryAddress != null && !deliveryAddress.isBlank()) ? deliveryAddress : buyer.getIndustryAddress());
            order.setStatus(OrderStatus.placed);
            order.setPaymentStatus(PaymentStatus.pending);
            order.setDate(LocalDateTime.now());

            batch.add(order);
        }
        orderHistoryRepo.saveAllAndFlush(batch);//all the changes will be made at single instance

        orderconfirmationemailbody.append("Happy to have you as our customer");

        entityManager.clear();

        String subject = "Order confirmation receipt";
        //these thread won't interrupt order flow
        sendMailInBackground.sendOrderPlacementMailToSeller(emailBody);//a new thread
        sendMailInBackground.sendMailToBuyer(buyerId, subject, orderconfirmationemailbody.toString());//a new thread

        System.out.println("generated order id: "+generatedOrderId);
        return generatedOrderId;//after every required operation is completed, the orderid is returned to the user
    }

    @Transactional
    public boolean updateOrderStatus(String orderId, String userId, String cropId, OrderStatus newStatus) {

        //only after successful integration of payment gateway, the PaymentStatus can be handled correctly
        PaymentStatus paymentStatus;
        if(newStatus.name().equalsIgnoreCase(OrderStatus.rejected.name()))
            paymentStatus = PaymentStatus.denied;
        else if(newStatus.name().equalsIgnoreCase(OrderStatus.delivered.name()))
            paymentStatus = PaymentStatus.paid;
        else
            paymentStatus = PaymentStatus.pending;

        int updateStatus = orderHistoryRepo.updateOrderStatus(newStatus, paymentStatus.name(), orderId, userId, cropId);

        if(updateStatus > 0){
            entityManager.clear();
            return true;
        }else{
            entityManager.clear();
            return false;
        }
    }


    @Transactional
    public boolean cancelOrder(String orderId, String sellerId, String cropId, Role cancelledBy, String reason) {
        System.out.println("cancelled by :"+cancelledBy);
        int ordercancellationstatus;

        if(sellerId == null || cropId == null){
            ordercancellationstatus = orderHistoryRepo.cancelWholeOrder(cancelledBy.name(), reason, orderId);//Hibernate's default for a native-query enum parameter is EnumType.ORDINAL, not the field's @Enumerated(STRING) annotation, that is why we are passing a string to the db, not the Role object
        }else{
            ordercancellationstatus = orderHistoryRepo.cancelOrderLine(cancelledBy.name(), reason, orderId, sellerId, cropId);//Hibernate's default for a native-query enum parameter is EnumType.ORDINAL, not the field's @Enumerated(STRING) annotation, that is why we are passing a string to the db, not the Role object
        }

        if (ordercancellationstatus > 0) {
            entityManager.clear();

            List<OrderHistory> orders;
            if(sellerId == null || cropId == null) {
                orders = orderHistoryRepo.findAllByIdOrderId(orderId);//since we use embedded composite primary keys, we should use id.orderid, not just orderid
            }else{
                //in this case, the orderHistory list will contain only one element
                orders = orderHistoryRepo.findAllById(new OrderHistoryId(orderId, sellerId, cropId));//since we use embedded composite primary keys, we should use id.orderid, not just orderid
            }

            if (!orders.isEmpty()) {
                OrderHistory firstrow = orders.get(0);
                // Notify Buyer
                buyerDetailsRepo.findById(firstrow.getBuyerId()).ifPresent(buyer -> {
                    String subject = "Order Cancellation Notice - Order #" + orderId;
                    String body;
                    if(cancelledBy.name().equalsIgnoreCase("buyer")){
                        body = String.format("Dear %s,\\n\\nYour order #%s has been CANCELLED successfully by your request.\\nReason: %s\\n\\nBest regards,\\nFarmDregs Team", buyer.getIndustryName(), orderId, reason);
                    }else{
                        body = String.format("Dear %s,\\n\\nYour order #%s has been CANCELLED the %s.\\nReason: %s\\n\\nBest regards,\\nFarmDregs Team", buyer.getIndustryName(), orderId, cancelledBy.name(), reason);
                    }
                    sendMailInBackground.sendMailToBuyer(buyer.getBuyerId(), subject, body);
                });

                // Notify Seller(s)
                OrderHistoryId oid;
                Map<String, List<String>> cancelledOrderItems = new HashMap<>();

                for(OrderHistory o : orders) {
                    oid = o.getId();

                    if (cancelledOrderItems.containsKey(oid.getSellerId())) {
                        if (cancelledOrderItems.get(oid.getSellerId()).contains(oid.getCropId())) {
                            continue;//this is not possible, because the database does not allow multiple entries for a single product with in a single order
                        } else {
                            cancelledOrderItems.get(oid.getSellerId()).add(oid.getCropId());
                        }
                    } else {
                        cancelledOrderItems.put(oid.getSellerId(), new ArrayList<String>());
                        cancelledOrderItems.get(oid.getSellerId()).add(oid.getCropId());
                    }
                }

                for(Map.Entry<String, List<String>> entry: cancelledOrderItems.entrySet()){
                    farmerDetailsRepo.findById(entry.getKey()).ifPresent(farmer -> {
                        String subject = "Order Cancelled - Order #" + orderId;
                        String body;
                        if(cancelledBy.name().equalsIgnoreCase("seller")){
                            body = String.format("Dear %s,\\n\\nOrder #%s for %s has been CANCELLED successfully by your request.\\nReason: %s\\n\\nBest regards,\\nFarmDregs Team", farmer.getFullName(), orderId, entry.getValue(), reason);
                        }else{
                            body = String.format("Dear %s,\\n\\nOrder #%s for %s has been CANCELLED by the %s.\\nReason: %s\\n\\nBest regards,\\nFarmDregs Team", farmer.getFullName(), orderId, entry.getValue(), cancelledBy.name(), reason);
                        }

                        sendMailInBackground.sendOrderCancellationEmailToSeller(farmer.getEmailId(), subject, body);
                    });
                }
            }
            return ordercancellationstatus >= 1;
        }else{
            System.err.println("order cancellation failed: "+ orderId);
            return ordercancellationstatus >= 1;
        }


    }

    //this service will be implemented completely after integrating a payment gateway
    public boolean completeOrderPayment(String orderId, PaymentStatus paymentStatus){

        //since this service does not have a payment gateway integration, the orderpaymentcompletionstatus will remain 0
        int orderpaymentcompletionstatus = 0; //orderHistoryRepo.updatePaymentStatus(orderId, paymentStatus);

        if (orderpaymentcompletionstatus > 0) {
            entityManager.clear();

            List<OrderHistory> orders = orderHistoryRepo.findAllByIdOrderId(orderId);//since we use embedded composite primary keys, we should use id.orderid, not just orderid

            if (!orders.isEmpty()) {
                OrderHistory firstrow = orders.get(0);
                // Notify Buyer
                buyerDetailsRepo.findById(firstrow.getBuyerId()).ifPresent(buyer -> {
                    String subject = "Payment Completion Notice - Order #" + orderId;
                    String body = String.format("Dear %s,\\n\\nYour order payment for the order #%s has been completed successfully.\\n\\nFarmDregs Team", buyer.getIndustryName(), orderId);
                    emailService.sendEmail(buyer.getEmailId(), subject, body);
                });

                // Notify Seller(s)
                OrderHistoryId oid;
                Map<String, List<String>> OrderItems = new HashMap<>();
                Set<String> sellerIdSet = new HashSet<>();

                for(OrderHistory o : orders) {
                    oid = o.getId();
                    sellerIdSet.add(oid.getSellerId());

                    if (sellerIdSet.contains(oid.getSellerId())) {
                        if(OrderItems.containsKey(oid.getSellerId())){
                            if (OrderItems.get(oid.getSellerId()).contains(oid.getCropId())) {
                                continue;//this is not possible, because the database does not allow multiple entries for a single product with in a single order
                            } else {
                                OrderItems.get(oid.getSellerId()).add(oid.getCropId());
                            }
                        }else{
                            System.err.println("Seller ID not found in OrderItems");
                        }

                    } else {
                        OrderItems.put(oid.getSellerId(), new ArrayList<String>());
                        OrderItems.get(oid.getSellerId()).add(oid.getCropId());
                        sellerIdSet.add(oid.getSellerId());
                    }
                }

                for(Map.Entry<String, List<String>> entry: OrderItems.entrySet()){
                    farmerDetailsRepo.findById(entry.getKey()).ifPresent(farmer -> {
                        String subject = "Payment Completed - Order #" + orderId;
                        String body = String.format("Dear %s,\\n\\nOrder payment for the order #%s for %s has been completed successfully.\\n\\nBest regards,\\nFarmDregs Team", farmer.getFullName(), orderId, entry.getValue());
                        emailService.sendEmail(farmer.getEmailId(), subject, body);
                    });
                }
            }
            return true;
        }else{
            System.err.println("order cancellation failed: "+ orderId);
            return false;
        }
    }
}