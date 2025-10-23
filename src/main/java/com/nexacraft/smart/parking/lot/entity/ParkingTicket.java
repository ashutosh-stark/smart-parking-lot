package com.nexacraft.smart.parking.lot.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;

@Data
@Entity
public class ParkingTicket {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long ticketId;
    private String vehicleNumber;
    private LocalDateTime vehicleEntryTime;
    private  LocalDateTime vehicleExitTime;
    private boolean isPaid;
    private VehicleType vehicleType;
    private double fee;
    @ManyToOne
    @JoinColumn(name = "parking_spot_id")
    private ParkingSpot parkingSpot;
}
