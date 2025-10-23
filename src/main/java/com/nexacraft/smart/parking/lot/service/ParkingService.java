package com.nexacraft.smart.parking.lot.service;

import com.nexacraft.smart.parking.lot.dto.ParkingFloorDTO;
import com.nexacraft.smart.parking.lot.dto.ParkingFloorReponse;
import com.nexacraft.smart.parking.lot.dto.ParkingLotDTO;
import com.nexacraft.smart.parking.lot.dto.ParkingSpotDTO;
import com.nexacraft.smart.parking.lot.entity.*;
import com.nexacraft.smart.parking.lot.repository.*;
import com.nexacraft.smart.parking.lot.stategy.allocation.AllocationStrategy;
import com.nexacraft.smart.parking.lot.stategy.fee.FeeCalculationStrategy;
import com.nexacraft.smart.parking.lot.stategy.payment_processor.PaymentProcessor;
import com.nexacraft.smart.parking.lot.exception.IdNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class ParkingService {

    private static final Logger logger = LoggerFactory.getLogger(ParkingService.class);
    private static final Logger auditLogger = LoggerFactory.getLogger("AUDIT");

    @Autowired
    AllocationStrategy allocationStrategy;

    @Autowired
    ParkingLotRepository parkingLotRepository;

    @Autowired
    VehicleRepository vehicleRepository;

    @Autowired
    ParkingSpotRepository parkingSpotRepository;

    @Autowired
    ParkingFloorRepository parkingFloorRepository;

    @Autowired
    PaymentProcessor paymentProcessor;

    @Autowired
    ParkingTicketRepository parkingTicketRepository;

    @Autowired
    FeeCalculationStrategy feeCalculationStrategy;

    // Allocate the vehicle to a spot
    @Transactional
    public ParkingTicket allocateSpot(Vehicle vehicle, Long parkingLotId) throws IdNotFoundException{
        String requestId = UUID.randomUUID().toString();
        MDC.put("requestId", requestId);
      //  MDC.put("vehicleId", vehicle.getVehicleId().toString());
     //   MDC.put("parkingLotId", parkingLotId.toString());
        
        logger.info("Starting spot allocation for vehicle: {} in parking lot: {}", 
                   vehicle.getVehicleNumber(), parkingLotId);
        
        try {
            ParkingLot lot = parkingLotRepository.findById(parkingLotId)
                    .orElseThrow(() -> {
                        logger.error("Parking lot not found with ID: {}", parkingLotId);
                        return new IllegalArgumentException("No ParkingLot found");
                    });

            Vehicle parkingVehicle = vehicleRepository.findById(vehicle.getVehicleId())
                    .orElseThrow(() -> {
                        logger.error("Vehicle not found with ID: {}", vehicle.getVehicleId());
                        return new IdNotFoundException("No Vehicle Found");
                    });

            logger.debug("Found parking lot: {} and vehicle: {}", lot.getName(), parkingVehicle.getVehicleNumber());
            
            long startTime = System.currentTimeMillis();
            ParkingSpot spot = allocationStrategy.allocate(parkingVehicle, lot);
            long allocationTime = System.currentTimeMillis() - startTime;
            
            logger.debug("Spot allocation took {} ms", allocationTime);
            
            if(spot == null){
                logger.warn("No available spots found for vehicle type: {} in parking lot: {}", 
                           parkingVehicle.getVehicleType(), parkingLotId);
                throw new RuntimeException("No spot left in lot");
            }
            
            logger.info("Allocated spot: {} for vehicle: {}", spot.getSpotId(), parkingVehicle.getVehicleNumber());
            
            spot.setOccupied(true);
            parkingSpotRepository.save(spot);
            
            logger.debug("Updated spot {} status to occupied", spot.getSpotId());

            ParkingTicket ticket = new ParkingTicket();
            ticket.setVehicleNumber(parkingVehicle.getVehicleNumber());
            ticket.setVehicleEntryTime(LocalDateTime.now());
            ticket.setVehicleType(parkingVehicle.getVehicleType());
            ticket.setPaid(false);
            ticket.setParkingSpot(spot);

            ParkingTicket savedTicket = parkingTicketRepository.save(ticket);
            
            auditLogger.info("Vehicle entry - Vehicle: {}, Spot: {}, Entry Time: {}, Ticket ID: {}", 
                           parkingVehicle.getVehicleNumber(), spot.getSpotId(), 
                           ticket.getVehicleEntryTime(), savedTicket.getTicketId());
            
            logger.info("Successfully allocated spot {} to vehicle {} with ticket ID: {}", 
                       spot.getSpotId(), parkingVehicle.getVehicleNumber(), savedTicket.getTicketId());
            
            return savedTicket;
            
        } catch (Exception e) {
            logger.error("Error allocating spot for vehicle: {} in parking lot: {}", 
                        vehicle.getVehicleNumber(), parkingLotId, e);
            throw e;
        } finally {
            MDC.clear();
        }
    }

    // Add a vehicle
    public List<Vehicle> addVehicle(List<Vehicle> vehicles){
      return vehicleRepository.saveAll(vehicles);
    }


    public List<Vehicle> getAllVehicle(){
        return vehicleRepository.findAll();
    }


    // add Spot
    public ParkingSpot addParkingSpot(ParkingSpot spot){
        return parkingSpotRepository.save(spot);
    }

    // add floor
    public ParkingFloor addParkingFloor(ParkingFloor floor){
        return parkingFloorRepository.save(floor);
    }

    // unPark Vehicle from the spot
    // in order to un park a vehicle we need to calculate the fee and do the payment for the
    // vehicle and reset the spot for further use
    // return back the parking ticket with amount as paid

    @Transactional
    public ParkingTicket unParkVehicle(Long ticketId){
        String requestId = UUID.randomUUID().toString();
        MDC.put("requestId", requestId);
        MDC.put("ticketId", ticketId.toString());
        
        logger.info("Starting vehicle exit process for ticket ID: {}", ticketId);
        
        try {
            // hence check the ticket, calculate the fee and pay the price
            ParkingTicket ticket = parkingTicketRepository.findById(ticketId)
                    .orElseThrow(() -> {
                        logger.error("Parking ticket not found with ID: {}", ticketId);
                        return new RuntimeException("Parking Ticket not found");
                    });

            if(ticket.getVehicleExitTime() != null) {
                logger.warn("Vehicle has already exited for ticket ID: {}", ticketId);
                throw new RuntimeException("Vehicle has already exited");
            }

            logger.debug("Found ticket for vehicle: {} with entry time: {}", 
                        ticket.getVehicleNumber(), ticket.getVehicleEntryTime());

            //  calculate the fee for the vehicle
            long startTime = System.currentTimeMillis();
            double fee = feeCalculationStrategy.calculateFee(ticket);
            long feeCalculationTime = System.currentTimeMillis() - startTime;
            
            logger.info("Calculated fee: {} for vehicle: {} (calculation took {} ms)", 
                       fee, ticket.getVehicleNumber(), feeCalculationTime);
            
            // one the fee is calculated do the payment process and unPark the vehicle
            long paymentStartTime = System.currentTimeMillis();
            boolean paymentSuccess = paymentProcessor.processPayment(ticket, fee);
            long paymentTime = System.currentTimeMillis() - paymentStartTime;
            
            logger.debug("Payment processing took {} ms, success: {}", paymentTime, paymentSuccess);
            
            ticket.setPaid(paymentSuccess);
            ticket.setFee(fee);
            ticket.setVehicleExitTime(LocalDateTime.now());
            
            ParkingSpot spot = ticket.getParkingSpot();
            if(spot != null) {
                spot.setOccupied(false);
                parkingSpotRepository.save(spot);
                logger.debug("Freed up spot: {} for vehicle: {}", spot.getSpotId(), ticket.getVehicleNumber());
            }
            
            ParkingTicket savedTicket = parkingTicketRepository.save(ticket);
            
            auditLogger.info("Vehicle exit - Vehicle: {}, Spot: {}, Exit Time: {}, Fee: {}, Payment Success: {}", 
                           ticket.getVehicleNumber(), spot != null ? spot.getSpotId() : "N/A", 
                           ticket.getVehicleExitTime(), fee, paymentSuccess);
            
            logger.info("Successfully processed exit for vehicle: {} with ticket ID: {}, fee: {}", 
                       ticket.getVehicleNumber(), ticketId, fee);
            
            return savedTicket;
            
        } catch (Exception e) {
            logger.error("Error processing vehicle exit for ticket ID: {}", ticketId, e);
            throw e;
        } finally {
            MDC.clear();
        }
    }

    public List<Vehicle> vehicleList(){
        return vehicleRepository.findAll();
    }


    public ParkingLotDTO assignParkingLotToParkingFloorAndCreate(Long parkingLotId, List<ParkingFloor> parkingFloors){

        ParkingLot registeredLot = parkingLotRepository.findById(parkingLotId).get();

        // after doing so if we register the parking floors it will automatically
        // create the parking floors in the table and register them as well in he parking lot

        for(ParkingFloor floor : parkingFloors){
            floor.setParkingLot(registeredLot);
        }
        if(registeredLot.getFloors() == null){
            registeredLot.setFloors(new ArrayList<>());
        }

        registeredLot.getFloors().addAll(parkingFloors);

     ParkingLot reParkingLot =   parkingLotRepository.save(registeredLot);


         ParkingLotDTO response = new ParkingLotDTO();
         response.setId(registeredLot.getId());
         response.setName(registeredLot.getName());
         response.setAddress(registeredLot.getAddress());

         List<ParkingFloorDTO> floorDTOs = reParkingLot.getFloors()
         .stream().map(floor ->{
            ParkingFloorDTO floorDTO = new ParkingFloorDTO();
            floorDTO.setId(floor.getFloorId());
            floorDTO.setUnderMaintenance(floor.isUnderMaintenance());
            floorDTO.setIsFull(floor.getIsFull());
            return floorDTO;
         }).collect(Collectors.toList());
         response.setFloors(floorDTOs);
         return response; 


    }

    public ParkingFloorReponse  assignParkingSpotToFloorAndCreate(Long floorId, List<ParkingSpot> spots){
        ParkingFloor registeredParkingFloor = parkingFloorRepository.findById(floorId)
                .orElseThrow(() -> new RuntimeException("Parking Floor not found"));

        for(ParkingSpot spot : spots){
            spot.setParkingFloor(registeredParkingFloor);
        }
        if(registeredParkingFloor.getParkingSpots() == null){
            registeredParkingFloor.setParkingSpots(new ArrayList<>());
        }

        registeredParkingFloor.getParkingSpots().addAll(spots);


        ParkingFloor parkingFloor =  parkingFloorRepository.save(registeredParkingFloor);
        List<ParkingSpotDTO> spotDTOS = parkingFloor.getParkingSpots()
                .stream().map(p -> {
                    ParkingSpotDTO spotDTO = new ParkingSpotDTO();
                    spotDTO.setSpotType(p.getSpotType());
                    spotDTO.setSpotId(p.getSpotId());
                    spotDTO.setUnderMaintenance(p.isUnderMaintenance());
                    spotDTO.setOccupied(p.isOccupied());

                    return spotDTO;
                }).toList();

        ParkingFloorReponse response = new ParkingFloorReponse();
        response.setSpots(spotDTOS);
        response.setId(parkingFloor.getFloorId());
        response.setUnderMaintenance(parkingFloor.isUnderMaintenance());
        response.setFull(parkingFloor.getIsFull());
        return response;
    }


    public ParkingLot addParkingLot(ParkingLot lot) {
        return parkingLotRepository.save(lot);
    }
}
