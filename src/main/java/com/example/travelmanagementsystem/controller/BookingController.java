package com.example.travelmanagementsystem.controller;

import com.example.travelmanagementsystem.entity.Booking;
import com.example.travelmanagementsystem.service.BookingService;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import jakarta.validation.Valid;
import com.example.travelmanagementsystem.dto.BookingResponseDTO;


@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    // Create a new booking
    // Create a new booking
    @PostMapping
    public BookingResponseDTO saveBooking(@Valid @RequestBody Booking booking) {
        Booking savedBooking = bookingService.saveBooking(booking);

        // Convert saved Booking Entity into DTO
        return bookingService.convertToDTO(savedBooking);
    }

    // Get all bookings
    // Get all bookings
    @GetMapping
    public List<BookingResponseDTO> getAllBookings() {
        return bookingService.getAllBookings();
    }

    // Get booking by ID
    @GetMapping("/{id}")
    public BookingResponseDTO getBookingById(@PathVariable Long id) {
        return bookingService.getBookingById(id);
    }

    // Update an existing booking
    // Update an existing booking
    // Update an existing booking
    @PutMapping("/{id}")
    public BookingResponseDTO updateBooking(
            @PathVariable Long id,
            @Valid @RequestBody Booking booking) {

        Booking updatedBooking = bookingService.updateBooking(id, booking);

        return bookingService.convertToDTO(updatedBooking);
    }

    // Delete a booking
    // Cancel an existing booking
    @PutMapping("/{id}/cancel")
    public BookingResponseDTO cancelBooking(@PathVariable Long id) {

        Booking cancelledBooking = bookingService.cancelBooking(id);

        return bookingService.convertToDTO(cancelledBooking);
    }
}