package com.example.travelmanagementsystem.repository;

import com.example.travelmanagementsystem.entity.Flight;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.time.LocalDateTime;

public interface FlightRepository extends JpaRepository<Flight, Long> {

    List<Flight> findBySourceAndDestinationAndDepartureTimeBetween(
            String source,
            String destination,
            LocalDateTime startDate,
            LocalDateTime endDate
    );
}