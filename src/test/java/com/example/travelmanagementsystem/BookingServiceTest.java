
package com.example.travelmanagementsystem;

import com.example.travelmanagementsystem.dto.BookingResponseDTO;
import com.example.travelmanagementsystem.entity.Booking;
import com.example.travelmanagementsystem.entity.Flight;
import com.example.travelmanagementsystem.entity.User;
import com.example.travelmanagementsystem.exception.ResourceNotFoundException;
import com.example.travelmanagementsystem.repository.BookingRepository;
import com.example.travelmanagementsystem.repository.FlightRepository;
import com.example.travelmanagementsystem.repository.UserRepository;
import com.example.travelmanagementsystem.service.BookingService;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

// Enable Mockito with JUnit 5
@ExtendWith(MockitoExtension.class)
class BookingServiceTest {

    // Mock the repositories
    @Mock
    private BookingRepository bookingRepository;

    @Mock
    private FlightRepository flightRepository;

    @Mock
    private UserRepository userRepository;

    // Inject mocked repositories into BookingService
    @InjectMocks
    private BookingService bookingService;

    // Simulate a logged-in user before each test
    @BeforeEach
    void setUp() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "rahul@gmail.com",
                        null
                )
        );
    }

    // Clear authentication after each test
    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    // Test 1: Create a booking successfully
    @Test
    void testSaveBooking() {

        User user = new User();
        user.setId(1L);
        user.setEmail("rahul@gmail.com");

        Flight flight = new Flight();
        flight.setId(1L);
        flight.setFlightNumber("AI101");
        flight.setPrice(new BigDecimal("5000"));
        flight.setAvailableSeats(10);

        Booking booking = new Booking();
        booking.setPassengerName("Rahul");
        booking.setPassengerEmail("rahul@gmail.com");
        booking.setNumberOfPassengers(2);

        Flight requestedFlight = new Flight();
        requestedFlight.setId(1L);
        booking.setFlight(requestedFlight);

        when(userRepository.findByEmail("rahul@gmail.com"))
                .thenReturn(Optional.of(user));

        when(flightRepository.findById(1L))
                .thenReturn(Optional.of(flight));

        when(bookingRepository.save(booking))
                .thenReturn(booking);

        Booking result = bookingService.saveBooking(booking);

        assertEquals("Rahul", result.getPassengerName());
        assertEquals("CONFIRMED", result.getBookingStatus());

        // Verify total price: 5000 x 2
        assertEquals(
                new BigDecimal("10000"),
                result.getTotalPrice()
        );

        // Verify available seats: 10 - 2 = 8
        assertEquals(8, flight.getAvailableSeats());

        assertEquals(user, result.getUser());
    }

    // Test 2: Create booking when flight does not exist
    @Test
    void testSaveBooking_FlightNotFound() {

        User user = new User();
        user.setId(1L);
        user.setEmail("rahul@gmail.com");

        Booking booking = new Booking();
        booking.setPassengerName("Rahul");
        booking.setPassengerEmail("rahul@gmail.com");
        booking.setNumberOfPassengers(2);

        Flight requestedFlight = new Flight();
        requestedFlight.setId(99L);
        booking.setFlight(requestedFlight);

        when(userRepository.findByEmail("rahul@gmail.com"))
                .thenReturn(Optional.of(user));

        when(flightRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> bookingService.saveBooking(booking)
        );
    }

    // Test 3: Booking when available seats are insufficient
    @Test
    void testSaveBooking_InsufficientSeats() {

        User user = new User();
        user.setId(1L);
        user.setEmail("rahul@gmail.com");

        Flight flight = new Flight();
        flight.setId(1L);
        flight.setFlightNumber("AI101");
        flight.setPrice(new BigDecimal("5000"));
        flight.setAvailableSeats(1);

        Booking booking = new Booking();
        booking.setPassengerName("Rahul");
        booking.setPassengerEmail("rahul@gmail.com");
        booking.setNumberOfPassengers(2);

        Flight requestedFlight = new Flight();
        requestedFlight.setId(1L);
        booking.setFlight(requestedFlight);

        when(userRepository.findByEmail("rahul@gmail.com"))
                .thenReturn(Optional.of(user));

        when(flightRepository.findById(1L))
                .thenReturn(Optional.of(flight));

        assertThrows(
                IllegalArgumentException.class,
                () -> bookingService.saveBooking(booking)
        );

        // Seats should remain unchanged
        assertEquals(1, flight.getAvailableSeats());
    }

    // Test 4: Update an existing booking
    @Test
    void testUpdateBooking() {

        User user = new User();
        user.setId(1L);
        user.setEmail("rahul@gmail.com");

        Flight flight = new Flight();
        flight.setId(1L);
        flight.setFlightNumber("AI101");
        flight.setPrice(new BigDecimal("5000"));
        flight.setAvailableSeats(10);

        Booking existingBooking = new Booking();
        existingBooking.setId(1L);
        existingBooking.setPassengerName("Rahul");
        existingBooking.setPassengerEmail("rahul@gmail.com");
        existingBooking.setNumberOfPassengers(1);
        existingBooking.setBookingStatus("CONFIRMED");
        existingBooking.setFlight(flight);

        Booking updatedBooking = new Booking();
        updatedBooking.setPassengerName("Rahul Sharma");
        updatedBooking.setPassengerEmail("rahul@gmail.com");
        updatedBooking.setNumberOfPassengers(2);

        when(userRepository.findByEmail("rahul@gmail.com"))
                .thenReturn(Optional.of(user));

        when(bookingRepository.findByIdAndUserId(1L, 1L))
                .thenReturn(Optional.of(existingBooking));

        when(bookingRepository.save(existingBooking))
                .thenReturn(existingBooking);

        Booking result = bookingService.updateBooking(1L, updatedBooking);

        assertEquals("Rahul Sharma", result.getPassengerName());
        assertEquals(2, result.getNumberOfPassengers());

        // Verify updated price: 5000 x 2
        assertEquals(
                new BigDecimal("10000"),
                result.getTotalPrice()
        );

        // Verify seats: 10 - 1 = 9
        assertEquals(9, flight.getAvailableSeats());
    }

    // Test 5: Cancel an existing booking
    @Test
    void testCancelBooking() {

        Flight flight = new Flight();
        flight.setId(1L);
        flight.setFlightNumber("AI101");
        flight.setAvailableSeats(8);

        Booking existingBooking = new Booking();
        existingBooking.setId(1L);
        existingBooking.setPassengerName("Rahul");
        existingBooking.setNumberOfPassengers(2);
        existingBooking.setBookingStatus("CONFIRMED");
        existingBooking.setFlight(flight);

        when(userRepository.findByEmail("rahul@gmail.com"))
                .thenReturn(Optional.of(createTestUser()));

        when(bookingRepository.findByIdAndUserId(1L, 1L))
                .thenReturn(Optional.of(existingBooking));

        when(bookingRepository.save(existingBooking))
                .thenReturn(existingBooking);

        Booking result = bookingService.cancelBooking(1L);

        assertEquals("CANCELLED", result.getBookingStatus());

        // Verify seats restored: 8 + 2 = 10
        assertEquals(10, flight.getAvailableSeats());
    }

    // Test 6: Cancel an already cancelled booking
    @Test
    void testCancelBooking_AlreadyCancelled() {

        Flight flight = new Flight();
        flight.setId(1L);
        flight.setAvailableSeats(10);

        Booking existingBooking = new Booking();
        existingBooking.setId(1L);
        existingBooking.setPassengerName("Rahul");
        existingBooking.setNumberOfPassengers(2);
        existingBooking.setBookingStatus("CANCELLED");
        existingBooking.setFlight(flight);

        when(userRepository.findByEmail("rahul@gmail.com"))
                .thenReturn(Optional.of(createTestUser()));

        when(bookingRepository.findByIdAndUserId(1L, 1L))
                .thenReturn(Optional.of(existingBooking));

        assertThrows(
                IllegalArgumentException.class,
                () -> bookingService.cancelBooking(1L)
        );

        // Seats must remain unchanged
        assertEquals(10, flight.getAvailableSeats());
    }

    // Test 7: Get all bookings for the logged-in user
    @Test
    void testGetAllBookings() {

        Flight flight = new Flight();
        flight.setId(1L);
        flight.setFlightNumber("AI101");
        flight.setAirlineName("Air India");
        flight.setSource("Pune");
        flight.setDestination("Delhi");

        Booking booking = new Booking();
        booking.setId(1L);
        booking.setPassengerName("Rahul");
        booking.setPassengerEmail("rahul@gmail.com");
        booking.setNumberOfPassengers(2);
        booking.setTotalPrice(new BigDecimal("10000"));
        booking.setBookingStatus("CONFIRMED");
        booking.setFlight(flight);

        when(userRepository.findByEmail("rahul@gmail.com"))
                .thenReturn(Optional.of(createTestUser()));

        when(bookingRepository.findBookingsByUserId(1L))
                .thenReturn(List.of(booking));

        List<BookingResponseDTO> result =
                bookingService.getAllBookings();

        assertEquals(1, result.size());
        assertEquals("Rahul", result.get(0).getPassengerName());
        assertEquals("AI101", result.get(0).getFlightNumber());
        assertEquals("Pune", result.get(0).getSource());
        assertEquals("Delhi", result.get(0).getDestination());
        assertEquals("CONFIRMED", result.get(0).getBookingStatus());
    }

    // Test 8: Get booking by ID successfully
    @Test
    void testGetBookingById() {

        Flight flight = new Flight();
        flight.setId(1L);
        flight.setFlightNumber("AI101");
        flight.setAirlineName("Air India");
        flight.setSource("Pune");
        flight.setDestination("Delhi");

        Booking booking = new Booking();
        booking.setId(1L);
        booking.setPassengerName("Rahul");
        booking.setPassengerEmail("rahul@gmail.com");
        booking.setNumberOfPassengers(2);
        booking.setTotalPrice(new BigDecimal("10000"));
        booking.setBookingStatus("CONFIRMED");
        booking.setFlight(flight);

        when(userRepository.findByEmail("rahul@gmail.com"))
                .thenReturn(Optional.of(createTestUser()));

        when(bookingRepository.findByIdAndUserId(1L, 1L))
                .thenReturn(Optional.of(booking));

        BookingResponseDTO result =
                bookingService.getBookingById(1L);

        assertEquals(1L, result.getBookingId());
        assertEquals("Rahul", result.getPassengerName());
        assertEquals("AI101", result.getFlightNumber());
        assertEquals("Pune", result.getSource());
        assertEquals("Delhi", result.getDestination());
        assertEquals("CONFIRMED", result.getBookingStatus());
        assertEquals(new BigDecimal("10000"), result.getTotalPrice());
    }

    // Test 9: Get booking when it does not belong to logged-in user
    @Test
    void testGetBookingById_NotFound() {

        when(userRepository.findByEmail("rahul@gmail.com"))
                .thenReturn(Optional.of(createTestUser()));

        when(bookingRepository.findByIdAndUserId(99L, 1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> bookingService.getBookingById(99L)
        );
    }

    // Test 10: Prevent updating a cancelled booking
    @Test
    void testUpdateBooking_AlreadyCancelled() {

        Flight flight = new Flight();
        flight.setId(1L);
        flight.setPrice(new BigDecimal("5000"));
        flight.setAvailableSeats(10);

        Booking existingBooking = new Booking();
        existingBooking.setId(1L);
        existingBooking.setPassengerName("Rahul");
        existingBooking.setNumberOfPassengers(1);
        existingBooking.setBookingStatus("CANCELLED");
        existingBooking.setFlight(flight);

        Booking updatedBooking = new Booking();
        updatedBooking.setPassengerName("Rahul Sharma");
        updatedBooking.setNumberOfPassengers(2);

        when(userRepository.findByEmail("rahul@gmail.com"))
                .thenReturn(Optional.of(createTestUser()));

        when(bookingRepository.findByIdAndUserId(1L, 1L))
                .thenReturn(Optional.of(existingBooking));

        assertThrows(
                IllegalArgumentException.class,
                () -> bookingService.updateBooking(1L, updatedBooking)
        );

        // Seats must remain unchanged
        assertEquals(10, flight.getAvailableSeats());
    }

    // Helper method to create a sample user
    private User createTestUser() {

        User user = new User();
        user.setId(1L);
        user.setEmail("rahul@gmail.com");

        return user;
    }
    // Test 11: Update booking when available seats are insufficient
    @Test
    void testUpdateBooking_InsufficientSeats() {

        // Create a flight with only 1 available seat
        Flight flight = new Flight();
        flight.setId(1L);
        flight.setPrice(new BigDecimal("5000"));
        flight.setAvailableSeats(1);

        // Create an existing booking for 1 passenger
        Booking existingBooking = new Booking();
        existingBooking.setId(1L);
        existingBooking.setPassengerName("Rahul");
        existingBooking.setNumberOfPassengers(1);
        existingBooking.setBookingStatus("CONFIRMED");
        existingBooking.setFlight(flight);

        // Request an update for 3 passengers
        Booking updatedBooking = new Booking();
        updatedBooking.setPassengerName("Rahul Sharma");
        updatedBooking.setNumberOfPassengers(3);

        // Mock logged-in user lookup
        when(userRepository.findByEmail("rahul@gmail.com"))
                .thenReturn(Optional.of(createTestUser()));

        // Mock booking lookup
        when(bookingRepository.findByIdAndUserId(1L, 1L))
                .thenReturn(Optional.of(existingBooking));

        // Verify that insufficient seats throw an exception
        assertThrows(
                IllegalArgumentException.class,
                () -> bookingService.updateBooking(1L, updatedBooking)
        );

        // Verify seats remain unchanged
        assertEquals(1, flight.getAvailableSeats());

        // Verify passenger count remains unchanged
        assertEquals(1, existingBooking.getNumberOfPassengers());
    }
    // Test 12: Update booking when booking does not exist
    @Test
    void testUpdateBooking_NotFound() {

        // Create updated booking details
        Booking updatedBooking = new Booking();
        updatedBooking.setPassengerName("Rahul Sharma");
        updatedBooking.setNumberOfPassengers(2);

        // Mock logged-in user lookup
        when(userRepository.findByEmail("rahul@gmail.com"))
                .thenReturn(Optional.of(createTestUser()));

        // Mock booking lookup: booking ID 99 does not exist
        when(bookingRepository.findByIdAndUserId(99L, 1L))
                .thenReturn(Optional.empty());

        // Verify that ResourceNotFoundException is thrown
        assertThrows(
                ResourceNotFoundException.class,
                () -> bookingService.updateBooking(99L, updatedBooking)
        );
    }
}
