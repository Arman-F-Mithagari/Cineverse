
package com.cineverse.backend.booking.repository;

import com.cineverse.backend.booking.entity.BookingSeat;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

@Repository
public interface BookingSeatRepository
                extends JpaRepository<BookingSeat, UUID> {

        List<BookingSeat> findAllByBookingId(UUID bookingId);

        List<BookingSeat> findAllByShowId(UUID showId);

        boolean existsByBookingIdAndSeatId(
                        UUID bookingId,
                        UUID seatId);

        long countByBookingId(UUID bookingId);

        @Lock(LockModeType.PESSIMISTIC_WRITE)
        @Query("""
                            SELECT bs
                            FROM BookingSeat bs
                            WHERE bs.bookingId = :bookingId
                            ORDER BY bs.seatId
                        """)
        List<BookingSeat> findAllByBookingIdForUpdate(
                        @Param("bookingId") UUID bookingId);
}
