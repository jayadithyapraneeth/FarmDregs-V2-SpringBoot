package com.springboottransition.farmdregs_v2_springboot.service.async;

import com.springboottransition.farmdregs_v2_springboot.dto.OrderEmailDTO;
import com.springboottransition.farmdregs_v2_springboot.repository.BuyerDetailsRepository;
import com.springboottransition.farmdregs_v2_springboot.service.EmailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Iterator;
import java.util.List;
import java.util.Map;

@Service
@Async
public class SendMailInBackground {

    @Autowired EmailService emailService;
    @Autowired BuyerDetailsRepository buyerDetailsRepo;

    public void sendMailToBuyer(String buyerId, String subject, String emailBody){
        String toEmailId = buyerDetailsRepo.findById(buyerId).get().getEmailId();
        emailService.sendEmail(toEmailId, subject, emailBody);
    }

    public void sendOrderPlacementMailToSeller(Map<String, List<OrderEmailDTO>> emailBody){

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

    public void sendOrderCancellationEmailToSeller(String toEmailId, String subject, String emailBody){
        emailService.sendEmail(toEmailId, subject, emailBody);
    }


}
