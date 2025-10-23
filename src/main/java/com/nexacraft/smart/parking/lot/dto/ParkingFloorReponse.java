package com.nexacraft.smart.parking.lot.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ParkingFloorReponse {
    private Long id;
    private boolean isUnderMaintenance;
    private boolean isFull;
    private List<ParkingSpotDTO> spots;
}
