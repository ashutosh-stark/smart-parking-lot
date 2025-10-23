package com.nexacraft.smart.parking.lot.repository;

import com.nexacraft.smart.parking.lot.entity.Vehicle;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface VehicleRepository  extends JpaRepository<Vehicle,Long> {
}
