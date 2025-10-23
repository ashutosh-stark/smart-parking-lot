package com.nexacraft.smart.parking.lot.dto;

import com.nexacraft.smart.parking.lot.entity.VehicleType;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ParkingSpotDTO {
    private Long spotId;
    private VehicleType spotType;
    private  boolean isUnderMaintenance;
    private  boolean isOccupied;
}
