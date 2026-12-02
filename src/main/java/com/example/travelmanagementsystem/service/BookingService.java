
package com.example.travelmanagementsystem.service;

import com.example.travelmanagementsystem.entity.Booking;
import com.example.travelmanagementsystem.entity.Flight;
import com.example.travelmanagementsystem.entity.User;

import com.example.travelmanagementsystem.exception.ResourceNotFoundException;

import com.example.travelmanagementsystem.repository.BookingRepository;
import com.example.travelmanagementsystem.repository.FlightRepository;
import com.example.travelmanagementsystem.repository.UserRepository;

import com.example.travelmanagementsystem.dto.BookingResponseDTO;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookingService {

    private final BookingRepository bookingRepository;
    private final FlightRepository flightRepository;
    private final UserRepository userRepository;

    // Constructor injection
    public BookingService(
            BookingRepository bookingRepository,
            FlightRepository flightRepository,
            UserRepository userRepository) {

        this.bookingRepository = bookingRepository;
        this.flightRepository = flightRepository;
        this.userRepository = userRepository;
    }

    // Get the currently logged-in user's ID
    private Long getLoggedInUserId() {

        // Get authentication details from Spring Security
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        // Get the logged-in user's email
        String email = authentication.getName();

        // Find the user in MySQL and return their ID
        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with email: " + email
                        ))
                .getId();
    }

    // 1. Create a new booking
    @Transactional
    public Booking saveBooking(Booking booking) {

        // Get the currently logged-in user
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        String email = authentication.getName();

        // Find the logged-in user in MySQL
        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "User not found with email: " + email
                        ));

        // Find the selected flight
        if (booking.getFlight() == null ||
                booking.getFlight().getId() == null) {
            throw new IllegalArgumentException("Flight ID is required");
        }

        Long flightId = booking.getFlight().getId();

        Flight flight = flightRepository.findById(flightId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Flight not found with ID: " + flightId
                        ));

        // Check available seats
        if (booking.getNumberOfPassengers() >
                flight.getAvailableSeats()) {
            throw new IllegalArgumentException(
                    "Not enough seats available"
            );
        }

        // Reduce available seats
        flight.setAvailableSeats(
                flight.getAvailableSeats()
                        - booking.getNumberOfPassengers()
        );

        flightRepository.save(flight);

        // Connect booking with flight
        booking.setFlight(flight);

        // Connect booking with the logged-in user
        booking.setUser(user);

        // Calculate total price automatically
        BigDecimal totalPrice = flight.getPrice().multiply(
                BigDecimal.valueOf(booking.getNumberOfPassengers())
        );

        booking.setTotalPrice(totalPrice);

        // Set booking status
        booking.setBookingStatus("CONFIRMED");

        // Set booking date
        booking.setBookingDate(LocalDateTime.now());

        // Save booking
        return bookingRepository.save(booking);
    }

    // 2. Get bookings belonging to the logged-in user
    // Get all bookings belonging to the logged-in user
    public List<BookingResponseDTO> getAllBookings() {

        // Get the ID of the currently logged-in user
        Long userId = getLoggedInUserId();

        // Fetch all bookings associated with this user
        return bookingRepository.findBookingsByUserId(userId)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    // 3. Get a booking belonging to the logged-in user
    public BookingResponseDTO getBookingById(Long id) {

        // Get the logged-in user's ID
        Long userId = getLoggedInUserId();

        // Find booking using booking ID and user ID
        Booking booking = bookingRepository
                .findByIdAndUserId(id, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found with ID: " + id
                        ));

        return convertToDTO(booking);
    }

    // 4. Update an existing booking
    @Transactional
    public Booking updateBooking(Long id, Booking updatedBooking) {

        // Get the logged-in user's ID
        Long userId = getLoggedInUserId();

        // Find only a booking belonging to this user
        Booking existingBooking = bookingRepository
                .findByIdAndUserId(id, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found with ID: " + id
                        ));

        // Do not allow updates to cancelled bookings
        if ("CANCELLED".equalsIgnoreCase(
                existingBooking.getBookingStatus())) {
            throw new IllegalArgumentException(
                    "Cannot update a cancelled booking"
            );
        }

        // Validate the new passenger count
        if (updatedBooking.getNumberOfPassengers() == null ||
                updatedBooking.getNumberOfPassengers() < 1) {
            throw new IllegalArgumentException(
                    "At least one passenger is required"
            );
        }

        // Get the flight associated with this booking
        Flight flight = existingBooking.getFlight();

        // Calculate the difference in passenger count
        int seatDifference =
                updatedBooking.getNumberOfPassengers()
                        - existingBooking.getNumberOfPassengers();

        // Check available seats if passenger count increases
        if (seatDifference > 0 &&
                seatDifference > flight.getAvailableSeats()) {
            throw new IllegalArgumentException(
                    "Not enough seats available"
            );
        }

        // Adjust available seats
        flight.setAvailableSeats(
                flight.getAvailableSeats() - seatDifference
        );

        flightRepository.save(flight);

        // Update passenger information
        existingBooking.setPassengerName(
                updatedBooking.getPassengerName()
        );

        existingBooking.setPassengerEmail(
                updatedBooking.getPassengerEmail()
        );

        existingBooking.setNumberOfPassengers(
                updatedBooking.getNumberOfPassengers()
        );

        // Recalculate total price
        BigDecimal totalPrice = flight.getPrice().multiply(
                BigDecimal.valueOf(
                        updatedBooking.getNumberOfPassengers()
                )
        );

        existingBooking.setTotalPrice(totalPrice);

        // Save updated booking
        return bookingRepository.save(existingBooking);
    }

    // 5. Cancel a booking belonging to the logged-in user
    @Transactional
    public Booking cancelBooking(Long id) {

        // Get the logged-in user's ID
        Long userId = getLoggedInUserId();

        // Find only a booking belonging to this user
        Booking existingBooking = bookingRepository
                .findByIdAndUserId(id, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Booking not found with ID: " + id
                        ));

        // Check if booking is already cancelled
        if ("CANCELLED".equalsIgnoreCase(
                existingBooking.getBookingStatus())) {
            throw new IllegalArgumentException(
                    "Booking is already cancelled"
            );
        }

        // Get associated flight
        Flight flight = existingBooking.getFlight();

        // Restore available seats
        flight.setAvailableSeats(
                flight.getAvailableSeats()
                        + existingBooking.getNumberOfPassengers()
        );

        flightRepository.save(flight);

        // Update booking status
        existingBooking.setBookingStatus("CANCELLED");

        // Save cancelled booking
        return bookingRepository.save(existingBooking);
    }

    // 6. Delete booking method calls cancellation
    public void deleteBooking(Long id) {
        cancelBooking(id);
    }

    // Convert Booking Entity into BookingResponseDTO
    public BookingResponseDTO convertToDTO(Booking booking) {

        BookingResponseDTO dto = new BookingResponseDTO();

        // Copy booking information
        dto.setBookingId(booking.getId());
        dto.setPassengerName(booking.getPassengerName());
        dto.setPassengerEmail(booking.getPassengerEmail());
        dto.setNumberOfPassengers(booking.getNumberOfPassengers());
        dto.setTotalPrice(booking.getTotalPrice());
        dto.setBookingStatus(booking.getBookingStatus());
        dto.setBookingDate(booking.getBookingDate());

        // Copy flight information
        Flight flight = booking.getFlight();

        dto.setFlightId(flight.getId());
        dto.setFlightNumber(flight.getFlightNumber());
        dto.setAirlineName(flight.getAirlineName());
        dto.setSource(flight.getSource());
        dto.setDestination(flight.getDestination());

        return dto;
    }
}
