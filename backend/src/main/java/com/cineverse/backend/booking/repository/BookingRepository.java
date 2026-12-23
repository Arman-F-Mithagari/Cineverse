
package com.cineverse.backend.booking.repository;

import com.cineverse.backend.booking.entity.Booking;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface BookingRepository extends JpaRepository<Booking, UUID> {

    Optional<Booking> findByBookingReference(String bookingReference);

    List<Booking> findAllByUserId(UUID userId);

    List<Booking> findAllByShowId(UUID showId);

    List<Booking> findAllByUserIdOrderByCreatedAtDesc(UUID userId);

    boolean existsByBookingReference(String bookingReference);
}

