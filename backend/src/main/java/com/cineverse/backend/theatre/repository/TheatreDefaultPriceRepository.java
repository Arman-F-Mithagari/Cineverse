
package com.cineverse.backend.theatre.repository;

import com.cineverse.backend.theatre.entity.TheatreDefaultPrice;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TheatreDefaultPriceRepository
        extends JpaRepository<TheatreDefaultPrice, UUID> {

    List<TheatreDefaultPrice> findAllByTheatreId(UUID theatreId);

    Optional<TheatreDefaultPrice> findByTheatreIdAndSeatCategory(
            UUID theatreId,
            String seatCategory
    );

    boolean existsByTheatreIdAndSeatCategory(
            UUID theatreId,
            String seatCategory
    );
}
