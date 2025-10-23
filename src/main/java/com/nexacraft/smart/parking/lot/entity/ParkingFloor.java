package com.nexacraft.smart.parking.lot.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Data
@Entity
@Getter
@Setter
public class ParkingFloor {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long floorId;
    private boolean isUnderMaintenance;
    private boolean isFull;

    // from ParkingFloor entity we are back refrencing to the parkingFloor field
    // hence creating an inverse and bidirectional relationship
    @OneToMany(mappedBy = "parkingFloor", cascade = CascadeType.ALL)
    List<ParkingSpot> parkingSpots;
    @ManyToOne
    @JoinColumn(name = "parking_lot_id")
    ParkingLot parkingLot;

    public boolean getIsFull() {
        return isFull;
    }
}
