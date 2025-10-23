package com.nexacraft.smart.parking.lot.stategy.fee;

import com.nexacraft.smart.parking.lot.entity.ParkingTicket;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.temporal.Temporal;

@Component("hourlyFee")
public class HourlyFeeStrategy implements FeeCalculationStrategy{
    
    private static final Logger logger = LoggerFactory.getLogger(HourlyFeeStrategy.class);
    private static final double HOURLY_RATE = 20.0;
    
    @Override
    public double calculateFee(ParkingTicket ticket) {
        logger.debug("Calculating hourly fee for ticket: {}, vehicle: {}", 
                    ticket.getTicketId(), ticket.getVehicleNumber());
        
        if(ticket.getVehicleEntryTime() == null) {
            logger.warn("Entry time is null for ticket: {}", ticket.getTicketId());
            return 0.0;
        }
        
        if(ticket.getVehicleExitTime() == null) {
            logger.warn("Exit time is null for ticket: {}, using current time", ticket.getTicketId());
            ticket.setVehicleExitTime(java.time.LocalDateTime.now());
        }
        
        long hours = Duration.between((Temporal) ticket.getVehicleEntryTime(), (Temporal) ticket.getVehicleExitTime()).toHours();
        double fee = HOURLY_RATE * hours;
        
        logger.info("Calculated fee for vehicle: {} - Hours: {}, Rate: ${}/hour, Total: ${}", 
                   ticket.getVehicleNumber(), hours, HOURLY_RATE, fee);
        
        return fee;
    }
}
