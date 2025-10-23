package com.nexacraft.smart.parking.lot.repository;

import com.nexacraft.smart.parking.lot.entity.ParkingSpot;
import com.nexacraft.smart.parking.lot.entity.ParkingTicket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ParkingTicketRepository extends JpaRepository<ParkingTicket,Long> {
}
