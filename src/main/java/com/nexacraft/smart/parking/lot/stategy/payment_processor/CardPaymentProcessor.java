package com.nexacraft.smart.parking.lot.stategy.payment_processor;

import com.nexacraft.smart.parking.lot.entity.ParkingTicket;
import org.springframework.stereotype.Component;

@Component("cardProcessor")
public class CardPaymentProcessor implements PaymentProcessor{
    @Override
    public boolean processPayment(ParkingTicket ticket, double fee) {
        System.out.println("Payment via card has been processed for vehicle: "+ ticket.getTicketId()+" of "+fee);
        return true;
    }
}
