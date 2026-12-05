
package com.example.travelmanagementsystem;

import com.example.travelmanagementsystem.entity.Flight;
import com.example.travelmanagementsystem.service.FlightService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import com.example.travelmanagementsystem.exception.ResourceNotFoundException;
import java.time.LocalDate;
import java.util.List;

@SpringBootTest(properties = {
        "JWT_SECRET=ThisIsAValidTestSecretKeyForJwtTesting123456789"
})
@AutoConfigureMockMvc(addFilters = false)
class FlightControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // Replace FlightService with a mock for this test
    @MockitoBean
    private FlightService flightService;

    // Test 1: Get all flights through the GET API
    @Test
    void testGetAllFlights() throws Exception {

        // Create sample flight data
        Flight flight = new Flight();
        flight.setId(1L);
        flight.setFlightNumber("AI101");
        flight.setAirlineName("Air India");
        flight.setSource("Pune");
        flight.setDestination("Delhi");
        flight.setDepartureTime(
                LocalDateTime.of(2026, 12, 15, 9, 0)
        );
        flight.setArrivalTime(
                LocalDateTime.of(2026, 12, 15, 11, 0)
        );
        flight.setPrice(new BigDecimal("5500.00"));
        flight.setAvailableSeats(100);

        // Tell the mock service what data to return
        when(flightService.getAllFlights())
                .thenReturn(List.of(flight));

        // Send a simulated HTTP GET request
        mockMvc.perform(get("/api/flights"))

                // Check that the API returns HTTP 200
                .andExpect(status().isOk())

                // Check the returned JSON data
                .andExpect(jsonPath("$[0].flightNumber")
                        .value("AI101"))
                .andExpect(jsonPath("$[0].source")
                        .value("Pune"))
                .andExpect(jsonPath("$[0].destination")
                        .value("Delhi"));
    }
    // Test 2: Get a flight by its ID
    @Test
    void testGetFlightById() throws Exception {

        // Create sample flight data
        Flight flight = new Flight();
        flight.setId(1L);
        flight.setFlightNumber("AI101");
        flight.setAirlineName("Air India");
        flight.setSource("Pune");
        flight.setDestination("Delhi");
        flight.setPrice(new BigDecimal("5500.00"));
        flight.setAvailableSeats(100);

        // Mock the service response
        when(flightService.getFlightById(1L))
                .thenReturn(flight);

        // Send GET request for flight ID 1
        mockMvc.perform(get("/api/flights/1"))

                // Verify HTTP 200 response
                .andExpect(status().isOk())

                // Verify flight details
                .andExpect(jsonPath("$.flightNumber")
                        .value("AI101"))
                .andExpect(jsonPath("$.airlineName")
                        .value("Air India"));
    }
    // Test 3: Check response when flight ID does not exist
    @Test
    void testGetFlightById_NotFound() throws Exception {

        // Simulate a flight that does not exist
        when(flightService.getFlightById(999L))
                .thenThrow(new ResourceNotFoundException(
                        "Flight not found with ID: 999"
                ));

        // Send GET request for a non-existing flight
        mockMvc.perform(get("/api/flights/999"))

                // Verify HTTP 404 response
                .andExpect(status().isNotFound());
    }
    // Test 4: Create a new flight using POST API
    @Test
    void testCreateFlight() throws Exception {

        String flightJson = """
            {
                "flightNumber": "AI505",
                "airlineName": "Air India",
                "source": "Mumbai",
                "destination": "Bangalore",
                "departureTime": "2026-12-15T09:00:00",
                "arrivalTime": "2026-12-15T11:00:00",
                "price": 6500.00,
                "availableSeats": 100
            }
            """;

        // Prepare the expected service response
        Flight savedFlight = new Flight();
        savedFlight.setId(4L);
        savedFlight.setFlightNumber("AI505");
        savedFlight.setAirlineName("Air India");
        savedFlight.setSource("Mumbai");
        savedFlight.setDestination("Bangalore");
        savedFlight.setPrice(new BigDecimal("6500.00"));
        savedFlight.setAvailableSeats(100);

        // Mock the service method
        when(flightService.saveFlight(
                org.mockito.ArgumentMatchers.any(Flight.class)
        )).thenReturn(savedFlight);

        // Send POST request
        mockMvc.perform(
                        org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                                .post("/api/flights")
                                .contentType("application/json")
                                .content(flightJson)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.flightNumber").value("AI505"))
                .andExpect(jsonPath("$.destination").value("Bangalore"));
    }
    // Test 5: Search flights by source, destination and date
    @Test
    void testSearchFlights() throws Exception {

        // Prepare sample flight
        Flight flight = new Flight();
        flight.setId(5L);
        flight.setFlightNumber("6E203");
        flight.setAirlineName("IndiGo");
        flight.setSource("Pune");
        flight.setDestination("Delhi");
        flight.setDepartureTime(
                LocalDateTime.of(2026, 12, 10, 10, 0)
        );
        flight.setPrice(new BigDecimal("5500.00"));
        flight.setAvailableSeats(90);

        // Mock the service response
        when(flightService.searchFlights(
                "Pune",
                "Delhi",
                LocalDate.of(2026, 12, 10)
        )).thenReturn(List.of(flight));

        // Send GET request to search flights
        mockMvc.perform(get("/api/flights/search")
                        .param("source", "Pune")
                        .param("destination", "Delhi")
                        .param("date", "2026-12-10"))

                // Verify successful response
                .andExpect(status().isOk())

                // Verify returned flight details
                .andExpect(jsonPath("$[0].flightNumber").value("6E203"))
                .andExpect(jsonPath("$[0].source").value("Pune"))
                .andExpect(jsonPath("$[0].destination").value("Delhi"));
    }
}
