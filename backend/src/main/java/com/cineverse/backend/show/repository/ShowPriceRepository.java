
package com.cineverse.backend.show.repository;

import com.cineverse.backend.show.entity.ShowPrice;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ShowPriceRepository extends JpaRepository<ShowPrice, UUID> {

    List<ShowPrice> findAllByShowId(UUID showId);

    Optional<ShowPrice> findByShowIdAndSeatCategory(
            UUID showId,
            String seatCategory
    );

    boolean existsByShowIdAndSeatCategory(
            UUID showId,
            String seatCategory
    );
}

