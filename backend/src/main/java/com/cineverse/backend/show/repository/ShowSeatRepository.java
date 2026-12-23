
package com.cineverse.backend.show.repository;

import com.cineverse.backend.show.entity.ShowSeat;
import com.cineverse.backend.show.entity.ShowSeatId;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ShowSeatRepository
        extends JpaRepository<ShowSeat, ShowSeatId> {

    List<ShowSeat> findAllByShowId(UUID showId);

    long countByShowId(UUID showId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT ss
        FROM ShowSeat ss
        WHERE ss.showId = :showId
        AND ss.seatId IN :seatIds
        ORDER BY ss.seatId
    """)
    List<ShowSeat> findSeatsForUpdate(
            @Param("showId") UUID showId,
            @Param("seatIds") List<UUID> seatIds
    );
}
