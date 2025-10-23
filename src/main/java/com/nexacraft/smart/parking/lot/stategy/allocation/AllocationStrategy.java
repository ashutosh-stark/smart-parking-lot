package com.nexacraft.smart.parking.lot.stategy.allocation;

import com.nexacraft.smart.parking.lot.entity.ParkingLot;
import com.nexacraft.smart.parking.lot.entity.ParkingSpot;
import com.nexacraft.smart.parking.lot.entity.Vehicle;

public interface AllocationStrategy {

     ParkingSpot allocate(Vehicle vehicle, ParkingLot parkingLot);
}
