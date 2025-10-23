package com.nexacraft.smart.parking.lot.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ParkingLotDTO {
    private Long id;
    private String name;
    private String address;
    private List<ParkingFloorDTO> floors;
}
