package com.nexacraft.smart.parking.lot.controller;

import com.nexacraft.smart.parking.lot.entity.Vehicle;
import com.nexacraft.smart.parking.lot.service.ParkingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/v1")
public class VehicleController {

    @Autowired
    ParkingService parkingService;

    // Add vehicle
    @PostMapping("/vehicles")
    public List<Vehicle> addVehicle(@RequestBody  List<Vehicle> vehicleList){
       return parkingService.addVehicle(vehicleList);
    }


    // Get List of Vehicle
    @GetMapping("/Vehicles")
    public List<Vehicle> getAllVehicle(){
        return  parkingService.getAllVehicle();
    }

}
