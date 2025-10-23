package com.nexacraft.smart.parking.lot.stategy.payment_processor;

import com.nexacraft.smart.parking.lot.entity.ParkingTicket;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

@Component("cashProcessor")
@Primary
public class CashPaymentProcessor implements PaymentProcessor{
    @Override
    public boolean processPayment(ParkingTicket ticket, double fee) {
        System.out.println("Payment processed via cash for vehicle: "+ ticket.getTicketId()+" of "+fee);
        return true;
    }
}
