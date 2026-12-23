
package com.cineverse.backend.booking.repository;

import com.cineverse.backend.booking.entity.BookingSeat;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface BookingSeatRepository
        extends JpaRepository<BookingSeat, UUID> {

    List<BookingSeat> findAllByBookingId(UUID bookingId);

    List<BookingSeat> findAllByShowId(UUID showId);

    boolean existsByBookingIdAndSeatId(
            UUID bookingId,
            UUID seatId
    );

    long countByBookingId(UUID bookingId);
}

