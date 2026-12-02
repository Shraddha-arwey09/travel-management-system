
package com.example.travelmanagementsystem.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.math.BigDecimal;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import com.example.travelmanagementsystem.entity.User;



@Entity
@Table(name = "bookings")
@Getter
@Setter
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Passenger name is required")
    @Column(nullable = false, length = 100)
    private String passengerName;

    @NotBlank(message = "Email is required")
    @Email(message = "Please enter a valid email address")
    private String passengerEmail;

    @NotNull(message = "Number of passengers is required")
    @Min(value = 1, message = "At least one passenger is required")
    private Integer numberOfPassengers;


    private LocalDateTime bookingDate;

    private BigDecimal totalPrice;

    private String bookingStatus;

    @ManyToOne
    @JoinColumn(name = "flight_id")
    private Flight flight;

    // Each booking belongs to the user who created it
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;
}