package com.nexacraft.smart.parking.lot.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;

import java.util.List;


@Data
@Getter
@Setter
@Entity
public class ParkingLot {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private  Long id;
    private  String name;
    private  String address;
    @OneToMany(mappedBy = "parkingLot", cascade = CascadeType.ALL )
    private List<ParkingFloor> floors;
}
