
package com.cineverse.backend.theatre.repository;

import com.cineverse.backend.theatre.entity.Seat;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SeatRepository extends JpaRepository<Seat, UUID> {

    List<Seat> findAllByScreenId(UUID screenId);

    List<Seat> findAllByScreenIdAndIsActiveTrue(UUID screenId);

    Optional<Seat> findBySeatIdAndScreenId(UUID seatId, UUID screenId);

    boolean existsByScreenIdAndSeatCode(UUID screenId, String seatCode);

    List<Seat> findAllByScreenIdAndSeatIdIn(UUID screenId, Collection<UUID> seatIds);
}

