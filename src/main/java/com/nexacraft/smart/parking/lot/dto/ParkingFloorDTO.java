package com.nexacraft.smart.parking.lot.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Data
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class ParkingFloorDTO {
    private Long id;
    private boolean isUnderMaintenance;
    private boolean isFull;

    public void setIsFull(boolean full) {
        this.isFull = full;
    }
}
