package com.nexacraft.smart.parking.lot.stategy.fee;

import com.nexacraft.smart.parking.lot.entity.ParkingTicket;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

@Component("flatFee")
@Primary
public class FlatFeeStrategy implements FeeCalculationStrategy {
    @Override
    public double calculateFee(ParkingTicket ticket) {
        return 50.0;
    }
}
