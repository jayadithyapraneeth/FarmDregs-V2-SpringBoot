package com.springboottransition.farmdregs_v2_springboot.service;

import com.springboottransition.farmdregs_v2_springboot.dto.OrderEmailDTO;
import com.springboottransition.farmdregs_v2_springboot.dto.OrderItemDTO;

import com.springboottransition.farmdregs_v2_springboot.entity.*;

import com.springboottransition.farmdregs_v2_springboot.repository.*;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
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

    @PersistenceContext
    private EntityManager entityManager;

    public List<OrderHistory> getBuyerOrders(String buyerId) {
        return orderHistoryRepo.findByBuyerIdOrderByDateDesc(buyerId);
    }

    public List<OrderHistory> getFarmerOrders(String farmerId) {
        return orderHistoryRepo.findBySellerIdOrderByDateAsc(farmerId);
    }

    @Transactional
    public String placeOrder(String buyerId, String deliveryAddress, List<OrderItemDTO> items) {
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

        sendMailToSeller(emailBody);
        sendMailToBuyer(buyerId, orderconfirmationemailbody.toString());

        return generatedOrderId;//after every required operation is completed, the orderid is returned to the user
    }

    @Transactional
    public boolean updateOrderStatus(String orderId, String sellerId, String cropId, OrderStatus newStatus) {
        int updateStatus = orderHistoryRepo.updateOrderStatus(orderId, sellerId, cropId, newStatus);
        if(updateStatus > 0){
            entityManager.clear();
            return true;
        }else{
            entityManager.clear();
            return false;
        }
    }

    @Async
    public void sendMailToSeller(Map<String,List<OrderEmailDTO>> emailBody){

            for(Map.Entry<String, List<OrderEmailDTO>> email : emailBody.entrySet()){//iterates each email to be sent
                OrderEmailDTO firstItem = email.getValue().getFirst();

                String toEmailId = email.getKey();
                String subject = "FarmDregs - New Order placement report: "+firstItem.getOrderId();
                StringBuilder body = new StringBuilder("Dear seller,\n\nA new order has placed by "+firstItem.getBuyerId()+", please prepare the consignment as soon as possible!\n Here is the order details: \n\t Order Id: "+firstItem.getOrderId()+"\n");
                double totalworth = (firstItem.getQuantity() * firstItem.getUnitPrice());

                    Iterator<OrderEmailDTO> iterator = email.getValue().iterator();

                    for (Iterator<OrderEmailDTO> iter = iterator; iter.hasNext();) {
                        OrderEmailDTO it = iter.next();
                        totalworth += (it.getQuantity() * it.getUnitPrice());
                        body.append("\t Product name: " + it.getCropId() +
                                "\n\t Quantity: " + it.getQuantity() +
                                "\n\t Unit price: " + it.getUnitPrice() +
                                "\n\t Total worth: " + (it.getQuantity() * it.getUnitPrice()) +
                                "\n");
                    }
                emailService.sendEmail(toEmailId, subject, body.toString());
            }
    }

    @Async
    public void sendMailToBuyer(String buyerId, String emailBody){
        String toEmailId = buyerDetailsRepo.findById(buyerId).get().getEmailId();

        String subject = "Order confirmation receipt";

        emailService.sendEmail(toEmailId, subject, emailBody);
    }

    public void cancelOrder(String orderId, Role cancelledBy, String reason) {
        int ordercancellationstatus = orderHistoryRepo.cancelOrder(orderId, OrderStatus.cancelled, cancelledBy, reason);

        if (ordercancellationstatus > 0) {
            entityManager.clear();

            List<OrderHistory> orders = orderHistoryRepo.findAllByIdOrderId(orderId);//since we use embedded composite primary keys, we should use id.orderid, not just orderid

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
                    emailService.sendEmail(buyer.getEmailId(), subject, body);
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
                        cancelledOrderItems.get(oid.getSellerId()).add(oid.getSellerId());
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
                        emailService.sendEmail(farmer.getEmailId(), subject, body);
                    });
                };
            }
        }else{
            System.err.println("order cancellation failed: "+ orderId);
            throw new RuntimeException("order cancellation failed: "+ orderId);
        }


    }

    //this service will be implemented completely after integrating a payment gateway
    public boolean completeOrderPayment(String orderId, PaymentStatus paymentStatus){

        int ordercpaymentcompletionstatus = 0; //orderHistoryRepo.updatePaymentStatus(orderId, paymentStatus);

        if (ordercpaymentcompletionstatus > 0) {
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
                        if (OrderItems.get(oid.getSellerId()).contains(oid.getCropId())) {
                            continue;//this is not possible, because the database does not allow multiple entries for a single product with in a single order
                        } else {
                            OrderItems.get(oid.getSellerId()).add(oid.getCropId());
                        }
                    } else {
                        OrderItems.put(oid.getSellerId(), new ArrayList<String>());
                        OrderItems.get(oid.getSellerId()).add(oid.getSellerId());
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
        }else{
            System.err.println("order cancellation failed: "+ orderId);
            throw new RuntimeException("order cancellation failed: "+ orderId);
        }

        return false;
    }
}