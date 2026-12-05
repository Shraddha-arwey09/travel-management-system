
package com.example.travelmanagementsystem;

import com.example.travelmanagementsystem.dto.BookingResponseDTO;
import com.example.travelmanagementsystem.entity.Booking;
import com.example.travelmanagementsystem.entity.Flight;
import com.example.travelmanagementsystem.service.BookingService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import java.util.List;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;


@SpringBootTest(properties = {
        "JWT_SECRET=ThisIsAValidTestSecretKeyForJwtTesting123456789"
})
@AutoConfigureMockMvc(addFilters = false)
class BookingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    // Mock BookingService to avoid actual database operations
    @MockitoBean
    private BookingService bookingService;

    // Test 1: Create a booking successfully
    @Test
    void testCreateBooking() throws Exception {

        // Prepare sample flight
        Flight flight = new Flight();
        flight.setId(3L);
        flight.setFlightNumber("6E-203");
        flight.setAirlineName("IndiGo");
        flight.setSource("Pune");
        flight.setDestination("Delhi");

        // Prepare sample booking
        Booking booking = new Booking();
        booking.setId(3L);
        booking.setPassengerName("Rahul Sharma");
        booking.setPassengerEmail("rahul@gmail.com");
        booking.setNumberOfPassengers(1);
        booking.setTotalPrice(new BigDecimal("5500.00"));
        booking.setBookingStatus("CONFIRMED");
        booking.setBookingDate(
                LocalDateTime.of(2026, 12, 10, 10, 0)
        );
        booking.setFlight(flight);

        // Prepare DTO response
        BookingResponseDTO responseDTO = new BookingResponseDTO();
        responseDTO.setBookingId(3L);
        responseDTO.setPassengerName("Rahul Sharma");
        responseDTO.setPassengerEmail("rahul@gmail.com");
        responseDTO.setNumberOfPassengers(1);
        responseDTO.setTotalPrice(new BigDecimal("5500.00"));
        responseDTO.setBookingStatus("CONFIRMED");
        responseDTO.setFlightId(3L);
        responseDTO.setFlightNumber("6E-203");
        responseDTO.setAirlineName("IndiGo");
        responseDTO.setSource("Pune");
        responseDTO.setDestination("Delhi");

        // Mock booking creation
        when(bookingService.saveBooking(any(Booking.class)))
                .thenReturn(booking);

        // Mock conversion from Booking entity to DTO
        when(bookingService.convertToDTO(booking))
                .thenReturn(responseDTO);

        // Prepare booking request JSON
        String bookingJson = """
                {
                    "passengerName": "Rahul Sharma",
                    "passengerEmail": "rahul@gmail.com",
                    "numberOfPassengers": 1,
                    "flight": {
                        "id": 3
                    }
                }
                """;

        // Send POST request to create booking
        mockMvc.perform(post("/api/bookings")
                        .contentType("application/json")
                        .content(bookingJson))

                // Verify HTTP 200 response
                .andExpect(status().isOk())

                // Verify booking response fields
                .andExpect(jsonPath("$.bookingId").value(3))
                .andExpect(jsonPath("$.passengerName")
                        .value("Rahul Sharma"))
                .andExpect(jsonPath("$.passengerEmail")
                        .value("rahul@gmail.com"))
                .andExpect(jsonPath("$.numberOfPassengers").value(1))
                .andExpect(jsonPath("$.bookingStatus")
                        .value("CONFIRMED"))
                .andExpect(jsonPath("$.flightNumber")
                        .value("6E-203"))
                .andExpect(jsonPath("$.destination")
                        .value("Delhi"));
    }
    // Test 2: Get all bookings
    @Test
    void testGetAllBookings() throws Exception {

        // Create sample booking response DTO
        BookingResponseDTO responseDTO = new BookingResponseDTO();

        responseDTO.setBookingId(3L);
        responseDTO.setPassengerName("Rahul Sharma");
        responseDTO.setPassengerEmail("rahul@gmail.com");
        responseDTO.setNumberOfPassengers(1);
        responseDTO.setTotalPrice(new BigDecimal("5500.00"));
        responseDTO.setBookingStatus("CONFIRMED");
        responseDTO.setFlightId(3L);
        responseDTO.setFlightNumber("6E-203");
        responseDTO.setAirlineName("IndiGo");
        responseDTO.setSource("Pune");
        responseDTO.setDestination("Delhi");

        // Mock service response
        when(bookingService.getAllBookings())
                .thenReturn(List.of(responseDTO));

        // Send GET request
        mockMvc.perform(get("/api/bookings"))

                // Verify HTTP 200 response
                .andExpect(status().isOk())

                // Verify returned booking details
                .andExpect(jsonPath("$[0].bookingId").value(3))
                .andExpect(jsonPath("$[0].passengerName")
                        .value("Rahul Sharma"))
                .andExpect(jsonPath("$[0].flightNumber")
                        .value("6E-203"));
    }
    // Test 3: Get booking by ID
    @Test
    void testGetBookingById() throws Exception {

        // Create sample booking response DTO
        BookingResponseDTO responseDTO = new BookingResponseDTO();

        responseDTO.setBookingId(3L);
        responseDTO.setPassengerName("Rahul Sharma");
        responseDTO.setPassengerEmail("rahul@gmail.com");
        responseDTO.setNumberOfPassengers(1);
        responseDTO.setTotalPrice(new BigDecimal("5500.00"));
        responseDTO.setBookingStatus("CONFIRMED");
        responseDTO.setFlightId(3L);
        responseDTO.setFlightNumber("6E-203");
        responseDTO.setAirlineName("IndiGo");
        responseDTO.setSource("Pune");
        responseDTO.setDestination("Delhi");

        // Mock service response
        when(bookingService.getBookingById(3L))
                .thenReturn(responseDTO);

        // Send GET request for booking ID 3
        mockMvc.perform(get("/api/bookings/3"))

                // Verify HTTP 200 response
                .andExpect(status().isOk())

                // Verify booking details
                .andExpect(jsonPath("$.bookingId").value(3))
                .andExpect(jsonPath("$.passengerName")
                        .value("Rahul Sharma"))
                .andExpect(jsonPath("$.flightNumber")
                        .value("6E-203"));
    }
    // Test 4: Update an existing booking
    @Test
    void testUpdateBooking() throws Exception {

        // Create sample updated booking DTO
        BookingResponseDTO responseDTO = new BookingResponseDTO();

        responseDTO.setBookingId(3L);
        responseDTO.setPassengerName("Rahul Sharma");
        responseDTO.setPassengerEmail("rahul@gmail.com");
        responseDTO.setNumberOfPassengers(2);
        responseDTO.setTotalPrice(new BigDecimal("11000.00"));
        responseDTO.setBookingStatus("CONFIRMED");
        responseDTO.setFlightId(3L);
        responseDTO.setFlightNumber("6E-203");
        responseDTO.setAirlineName("IndiGo");
        responseDTO.setSource("Pune");
        responseDTO.setDestination("Delhi");

        // Prepare updated booking entity
        Booking updatedBooking = new Booking();
        updatedBooking.setId(3L);
        updatedBooking.setPassengerName("Rahul Sharma");
        updatedBooking.setPassengerEmail("rahul@gmail.com");
        updatedBooking.setNumberOfPassengers(2);

        // Mock the service methods
        when(bookingService.updateBooking(
                org.mockito.ArgumentMatchers.eq(3L),
                any(Booking.class)
        )).thenReturn(updatedBooking);

        when(bookingService.convertToDTO(updatedBooking))
                .thenReturn(responseDTO);

        // Prepare update request JSON
        String bookingJson = """
            {
                "passengerName": "Rahul Sharma",
                "passengerEmail": "rahul@gmail.com",
                "numberOfPassengers": 2,
                "flight": {
                    "id": 3
                }
            }
            """;

        // Send PUT request
        mockMvc.perform(
                        org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                                .put("/api/bookings/3")
                                .contentType("application/json")
                                .content(bookingJson)
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bookingId").value(3))
                .andExpect(jsonPath("$.numberOfPassengers").value(2))
                .andExpect(jsonPath("$.totalPrice").value(11000.00))
                .andExpect(jsonPath("$.bookingStatus").value("CONFIRMED"));
    }
    // Test 5: Cancel an existing booking
    @Test
    void testCancelBooking() throws Exception {

        // Prepare the cancelled booking entity
        Booking cancelledBooking = new Booking();
        cancelledBooking.setId(3L);
        cancelledBooking.setPassengerName("Rahul Sharma");
        cancelledBooking.setPassengerEmail("rahul@gmail.com");
        cancelledBooking.setNumberOfPassengers(1);
        cancelledBooking.setBookingStatus("CANCELLED");

        // Prepare the DTO response
        BookingResponseDTO responseDTO = new BookingResponseDTO();
        responseDTO.setBookingId(3L);
        responseDTO.setPassengerName("Rahul Sharma");
        responseDTO.setPassengerEmail("rahul@gmail.com");
        responseDTO.setNumberOfPassengers(1);
        responseDTO.setTotalPrice(new BigDecimal("5500.00"));
        responseDTO.setBookingStatus("CANCELLED");
        responseDTO.setFlightId(3L);
        responseDTO.setFlightNumber("6E-203");
        responseDTO.setAirlineName("IndiGo");
        responseDTO.setSource("Pune");
        responseDTO.setDestination("Delhi");

        // Mock the service methods
        when(bookingService.cancelBooking(3L))
                .thenReturn(cancelledBooking);

        when(bookingService.convertToDTO(cancelledBooking))
                .thenReturn(responseDTO);

        // Send PUT request to cancel booking
        mockMvc.perform(
                        org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                                .put("/api/bookings/3/cancel")
                )
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.bookingId").value(3))
                .andExpect(jsonPath("$.bookingStatus").value("CANCELLED"));
    }
}
