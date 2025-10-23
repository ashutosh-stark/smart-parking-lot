package com.nexacraft.smart.parking.lot.stategy.allocation;

import com.nexacraft.smart.parking.lot.entity.ParkingFloor;
import com.nexacraft.smart.parking.lot.entity.ParkingLot;
import com.nexacraft.smart.parking.lot.entity.ParkingSpot;
import com.nexacraft.smart.parking.lot.entity.Vehicle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

@Component("FirstComeFirstServe")
@Primary
public class FirstComeFirstServe implements AllocationStrategy{
    
    private static final Logger logger = LoggerFactory.getLogger(FirstComeFirstServe.class);
    
    @Override
    public ParkingSpot allocate(Vehicle vehicle, ParkingLot parkingLot) {
        logger.debug("Starting FirstComeFirstServe allocation for vehicle: {} in parking lot: {}", 
                    vehicle.getVehicleNumber(), parkingLot.getName());
        
        int totalFloors = parkingLot.getFloors().size();
        int checkedFloors = 0;
        int checkedSpots = 0;
        
        // so we need to have the object of parking lot as
        // we in order to check if there is empty spot left in
        // the parking lot or not
        // ilterate over the floor and apot in order to check for a empty
        // spot of same vehicle size
        for(ParkingFloor floor : parkingLot.getFloors()){
            checkedFloors++;
            
            if(floor.getIsFull() || floor.isUnderMaintenance()){
                logger.debug("Skipping floor {} - Full: {}, Under Maintenance: {}", 
                            floor.getFloorId(), floor.getIsFull(), floor.isUnderMaintenance());
                continue;
            }
            
            logger.debug("Checking floor {} for available spots", floor.getFloorId());
            
            // otherwise check for spot
            for(ParkingSpot spot : floor.getParkingSpots()){
                checkedSpots++;
                
                // check if the parking spot is not under
                // maintanance or full
                if(!spot.isUnderMaintenance() &&
                !spot.isOccupied() && canFit(spot,vehicle)){
                    logger.info("Found available spot: {} for vehicle: {} on floor: {}", 
                               spot.getSpotId(), vehicle.getVehicleNumber(), floor.getFloorId());
                    logger.debug("Allocation completed - Checked {} floors, {} spots", checkedFloors, checkedSpots);
                    return spot;
                }
            }
        }
        
        logger.warn("No available spots found for vehicle: {} in parking lot: {} (checked {} floors, {} spots)", 
                   vehicle.getVehicleNumber(), parkingLot.getName(), checkedFloors, checkedSpots);
        return null;
    }

    boolean canFit(ParkingSpot spot, Vehicle vehicle){
        return  spot.getSpotType() == vehicle.getVehicleType();
    }
}
