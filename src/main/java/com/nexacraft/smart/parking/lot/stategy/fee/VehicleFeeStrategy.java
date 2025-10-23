package com.nexacraft.smart.parking.lot.stategy.fee;

import com.nexacraft.smart.parking.lot.entity.ParkingTicket;

public class VehicleFeeStrategy implements FeeCalculationStrategy{
    @Override
    public double calculateFee(ParkingTicket ticket) {
        // So the Fee will be calculated here according to the vehicle type
        switch (ticket.getVehicleType()){
            case Bus:
                return 50.0;

            case MotorCycle:
                return  15.0;

            case Car:
                return 25.0;
        }
        return  -1;
    }
}
