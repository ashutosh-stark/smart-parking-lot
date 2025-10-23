package com.nexacraft.smart.parking.lot.controller;

import com.nexacraft.smart.parking.lot.dto.ParkingFloorReponse;
import com.nexacraft.smart.parking.lot.dto.ParkingLotDTO;
import com.nexacraft.smart.parking.lot.entity.*;
import com.nexacraft.smart.parking.lot.exception.IdNotFoundException;
import com.nexacraft.smart.parking.lot.service.ParkingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1")
public class ParkingLotController {

    private static final Logger logger = LoggerFactory.getLogger(ParkingLotController.class);

    @Autowired
    ParkingService parkingService;


    // add lots, spot and floor
    @PostMapping("/lots")
    public ParkingLot createLot(@RequestBody  ParkingLot lot){
        return parkingService.addParkingLot(lot);
    }

    @PostMapping("/lots/register/{lotId}")
    public ParkingLotDTO registerAndCreateParkingFloor(@PathVariable("lotId") Long id, @RequestBody List<ParkingFloor> lot){
        return parkingService.assignParkingLotToParkingFloorAndCreate(id,lot);
    }

    @PostMapping("/spots/register/{floorId}")
    public ParkingFloorReponse registerAndCreateParkingSpot(@PathVariable("floorId") Long id, @RequestBody List<ParkingSpot> spots){
        return parkingService.assignParkingSpotToFloorAndCreate(id,spots);
    }


    // finding Spot at the time of entry
    @PostMapping("/entry/{lotId}")
    public ParkingTicket parkVehicle(@PathVariable("lotId") Long lotId, @RequestBody Vehicle vehicle) throws IdNotFoundException {
        String requestId = UUID.randomUUID().toString();
        MDC.put("requestId", requestId);
        MDC.put("endpoint", "entry");
        MDC.put("lotId", lotId.toString());
        
        logger.info("Received vehicle entry request for lot: {}, vehicle: {}", lotId, vehicle.getVehicleNumber());
        
        try {
            ParkingTicket ticket = parkingService.allocateSpot(vehicle, lotId);
            logger.info("Successfully processed entry request for vehicle: {} in lot: {}", 
                       vehicle.getVehicleNumber(), lotId);
            return ticket;
        } catch (Exception e) {
            logger.error("Failed to process entry request for vehicle: {} in lot: {}", 
                        vehicle.getVehicleNumber(), lotId, e);
            throw e;
        } finally {
            MDC.clear();
        }
    }

    // Exiting from Lot via Exit gate
    @PostMapping("/exit/{ticketId}")
    public ParkingTicket exitVehicle(@PathVariable("ticketId") Long ticketId){
        String requestId = UUID.randomUUID().toString();
        MDC.put("requestId", requestId);
        MDC.put("endpoint", "exit");
        MDC.put("ticketId", ticketId.toString());
        
        logger.info("Received vehicle exit request for ticket: {}", ticketId);
        
        try {
            ParkingTicket ticket = parkingService.unParkVehicle(ticketId);
            logger.info("Successfully processed exit request for ticket: {}", ticketId);
            return ticket;
        } catch (Exception e) {
            logger.error("Failed to process exit request for ticket: {}", ticketId, e);
            throw e;
        } finally {
            MDC.clear();
        }
    }
}
