
package com.example.travelmanagementsystem.service;

import com.example.travelmanagementsystem.repository.FlightRepository;
import com.example.travelmanagementsystem.entity.Flight;
import com.example.travelmanagementsystem.exception.ResourceNotFoundException;

import org.springframework.stereotype.Service;

import java.util.List;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class FlightService {

    private final FlightRepository flightRepository;

    // Constructor injection
    public FlightService(FlightRepository flightRepository) {
        this.flightRepository = flightRepository;
    }

    // 1. Get all flights
    public List<Flight> getAllFlights() {
        return flightRepository.findAll();
    }

    // 2. Save a new flight
    public Flight saveFlight(Flight flight) {
        return flightRepository.save(flight);
    }

    // 3. Get flight by ID
    public Flight getFlightById(Long id) {
        return flightRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Flight not found with ID: " + id
                        ));
    }

    // 4. Update an existing flight
    public Flight updateFlight(Long id, Flight updatedFlight) {

        Flight existingFlight = flightRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Flight not found with ID: " + id
                        ));

        existingFlight.setFlightNumber(updatedFlight.getFlightNumber());
        existingFlight.setAirlineName(updatedFlight.getAirlineName());
        existingFlight.setSource(updatedFlight.getSource());
        existingFlight.setDestination(updatedFlight.getDestination());
        existingFlight.setDepartureTime(updatedFlight.getDepartureTime());
        existingFlight.setArrivalTime(updatedFlight.getArrivalTime());
        existingFlight.setPrice(updatedFlight.getPrice());
        existingFlight.setAvailableSeats(updatedFlight.getAvailableSeats());

        return flightRepository.save(existingFlight);
    }

    // 5. Delete a flight
    public void deleteFlight(Long id) {
        flightRepository.deleteById(id);
    }

    // 6. Search flights by source, destination and date
    public List<Flight> searchFlights(
            String source,
            String destination,
            LocalDate date) {

        LocalDateTime startDate = date.atStartOfDay();
        LocalDateTime endDate = date.atTime(23, 59, 59);

        return flightRepository
                .findBySourceAndDestinationAndDepartureTimeBetween(
                        source,
                        destination,
                        startDate,
                        endDate
                );
    }
}
