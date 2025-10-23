package com.nexacraft.smart.parking.lot.stategy.allocation;

import com.nexacraft.smart.parking.lot.entity.ParkingLot;
import com.nexacraft.smart.parking.lot.entity.ParkingSpot;
import com.nexacraft.smart.parking.lot.entity.Vehicle;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

@Component("RandomSpotAllocation")
public class RandomSpotAllocation implements AllocationStrategy{

    Random random = new Random();
    @Override
    public ParkingSpot allocate(Vehicle vehicle, ParkingLot parkingLot) {

        List<ParkingSpot> available = parkingLot.getFloors().stream()
                .flatMap((floor) -> floor.getParkingSpots().stream()
                        .filter(spot -> !spot.isOccupied() &&
                                !spot.isUnderMaintenance()))
                .toList();

        if(available.isEmpty()) return null;

        return available.get(random.nextInt(available.size()));
    }
}
