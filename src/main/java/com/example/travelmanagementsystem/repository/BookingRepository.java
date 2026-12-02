
package com.example.travelmanagementsystem.repository;

import com.example.travelmanagementsystem.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    // Fetch every booking belonging to the specified user
    @Query("SELECT b FROM Booking b WHERE b.user.id = :userId")
    List<Booking> findBookingsByUserId(@Param("userId") Long userId);

    // Find one booking belonging to a particular user
    Optional<Booking> findByIdAndUserId(Long id, Long userId);
}