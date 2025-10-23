package com.nexacraft.smart.parking.lot.stategy.payment_processor;

import com.nexacraft.smart.parking.lot.entity.ParkingTicket;
import org.springframework.stereotype.Component;

@Component
public interface PaymentProcessor {

    boolean processPayment(ParkingTicket ticket , double fee);
}
