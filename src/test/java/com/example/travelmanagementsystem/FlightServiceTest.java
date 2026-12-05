
package com.example.travelmanagementsystem;

import com.example.travelmanagementsystem.entity.Flight;
import com.example.travelmanagementsystem.repository.FlightRepository;
import com.example.travelmanagementsystem.service.FlightService;
import com.example.travelmanagementsystem.exception.ResourceNotFoundException;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

// JUnit 5 extension to enable Mockito
@ExtendWith(MockitoExtension.class)
class FlightServiceTest {

    // Create a mock repository
    @Mock
    private FlightRepository flightRepository;

    // Inject the mock repository into FlightService
    @InjectMocks
    private FlightService flightService;

    // Test 1: Get all flights
    @Test
    void testGetAllFlights() {

        // Create sample flight records
        Flight flight1 = new Flight();
        flight1.setFlightNumber("AI101");
        flight1.setAirlineName("Air India");

        Flight flight2 = new Flight();
        flight2.setFlightNumber("6E202");
        flight2.setAirlineName("IndiGo");

        // Prepare the expected repository response
        List<Flight> flights = Arrays.asList(flight1, flight2);

        // Tell Mockito what the repository should return
        org.mockito.Mockito.when(flightRepository.findAll())
                .thenReturn(flights);

        // Call the service method
        List<Flight> result = flightService.getAllFlights();

        // Verify the result
        org.junit.jupiter.api.Assertions.assertEquals(2, result.size());
        org.junit.jupiter.api.Assertions.assertEquals(
                "AI101", result.get(0).getFlightNumber());
        org.junit.jupiter.api.Assertions.assertEquals(
                "6E202", result.get(1).getFlightNumber());
    }

    // Test 2: Get flight by ID when flight exists
    @Test
    void testGetFlightById_Success() {

        // Create a sample flight
        Flight flight = new Flight();
        flight.setFlightNumber("AI101");
        flight.setAirlineName("Air India");

        // Tell Mockito what the repository should return
        org.mockito.Mockito.when(flightRepository.findById(1L))
                .thenReturn(Optional.of(flight));

        // Call the service method
        Flight result = flightService.getFlightById(1L);

        // Verify the returned flight
        org.junit.jupiter.api.Assertions.assertEquals(
                "AI101", result.getFlightNumber());
        org.junit.jupiter.api.Assertions.assertEquals(
                "Air India", result.getAirlineName());
    }

    // Test 3: Get flight by ID when flight does not exist
    @Test
    void testGetFlightById_NotFound() {

        // Tell Mockito that the flight does not exist
        org.mockito.Mockito.when(flightRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Verify that ResourceNotFoundException is thrown
        org.junit.jupiter.api.Assertions.assertThrows(
                ResourceNotFoundException.class,
                () -> flightService.getFlightById(99L)
        );
    }

    // Test 4: Save a new flight
    @Test
    void testSaveFlight() {

        // Create a sample flight
        Flight flight = new Flight();
        flight.setFlightNumber("AI505");
        flight.setAirlineName("Air India");
        flight.setSource("Mumbai");
        flight.setDestination("Bangalore");

        // Mock repository save operation
        when(flightRepository.save(flight)).thenReturn(flight);

        // Call service method
        Flight result = flightService.saveFlight(flight);

        // Verify the saved flight details
        assertEquals("AI505", result.getFlightNumber());
        assertEquals("Air India", result.getAirlineName());
        assertEquals("Mumbai", result.getSource());
        assertEquals("Bangalore", result.getDestination());
    }

    // Test 5: Update an existing flight
    @Test
    void testUpdateFlight() {

        // Create an existing flight
        Flight existingFlight = new Flight();
        existingFlight.setFlightNumber("AI505");
        existingFlight.setAirlineName("Air India");
        existingFlight.setSource("Mumbai");
        existingFlight.setDestination("Bangalore");

        // Create updated flight details
        Flight updatedFlight = new Flight();
        updatedFlight.setFlightNumber("AI506");
        updatedFlight.setAirlineName("Air India Express");
        updatedFlight.setSource("Pune");
        updatedFlight.setDestination("Delhi");

        // Mock finding the existing flight
        when(flightRepository.findById(1L))
                .thenReturn(Optional.of(existingFlight));

        // Mock saving the updated flight
        when(flightRepository.save(existingFlight))
                .thenReturn(existingFlight);

        // Call update method
        Flight result = flightService.updateFlight(1L, updatedFlight);

        // Verify updated details
        assertEquals("AI506", result.getFlightNumber());
        assertEquals("Air India Express", result.getAirlineName());
        assertEquals("Pune", result.getSource());
        assertEquals("Delhi", result.getDestination());
    }
    // Test 6: Update flight when it does not exist
    @Test
    void testUpdateFlight_NotFound() {

        // Create updated flight details
        Flight updatedFlight = new Flight();
        updatedFlight.setFlightNumber("AI506");

        // Mock repository: flight ID 99 does not exist
        when(flightRepository.findById(99L))
                .thenReturn(Optional.empty());

        // Verify that ResourceNotFoundException is thrown
        assertThrows(
                ResourceNotFoundException.class,
                () -> flightService.updateFlight(99L, updatedFlight)
        );
    }
}
