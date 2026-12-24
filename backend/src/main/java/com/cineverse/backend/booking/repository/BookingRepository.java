
package com.cineverse.backend.booking.repository;

import com.cineverse.backend.booking.entity.Booking;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.time.Instant;

@Repository
public interface BookingRepository extends JpaRepository<Booking, UUID> {

    Optional<Booking> findByBookingReference(String bookingReference);

    List<Booking> findAllByUserId(UUID userId);

    List<Booking> findAllByShowId(UUID showId);

    List<Booking> findAllByUserIdOrderByCreatedAtDesc(UUID userId);

    boolean existsByBookingReference(String bookingReference);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
                SELECT b
                FROM Booking b
                WHERE b.bookingId = :bookingId
            """)
    Optional<Booking> findByIdForUpdate(
            @Param("bookingId") UUID bookingId);

    List<Booking> findAllByStatusAndExpiresAtBefore(
        String status,
        Instant expiresAt);
}
