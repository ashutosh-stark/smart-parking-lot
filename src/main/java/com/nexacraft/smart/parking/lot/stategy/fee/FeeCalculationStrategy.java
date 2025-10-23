package com.nexacraft.smart.parking.lot.stategy.fee;

import com.nexacraft.smart.parking.lot.entity.ParkingTicket;
import org.springframework.stereotype.Component;

@Component
public interface FeeCalculationStrategy {

    double calculateFee(ParkingTicket ticket);
}
