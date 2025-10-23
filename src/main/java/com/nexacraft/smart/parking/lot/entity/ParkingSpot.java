package com.nexacraft.smart.parking.lot.entity;


import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Data
@Entity
public class ParkingSpot {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long spotId;
    private VehicleType spotType;
    private  boolean isUnderMaintenance;
    private  boolean isOccupied;

    // Each parking spot is associated with one parking floor
    // with the joinColumn that acts as an foregin key to parking floor
    // hence parkingSpot will own the reletionship that means will have the foregin key
    @ManyToOne
    @JoinColumn(name = "floor_id")
    private  ParkingFloor parkingFloor;

    // While a single spot can be associated to multiple tickets
    @OneToMany(mappedBy = "parkingSpot")
    private List<ParkingTicket> parkingTicket;

}
