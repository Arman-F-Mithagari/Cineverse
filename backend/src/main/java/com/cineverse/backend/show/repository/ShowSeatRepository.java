
package com.cineverse.backend.show.repository;

import com.cineverse.backend.show.entity.ShowSeat;
import com.cineverse.backend.show.entity.ShowSeatId;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ShowSeatRepository
        extends JpaRepository<ShowSeat, ShowSeatId> {

    List<ShowSeat> findAllByShowId(UUID showId);

    long countByShowId(UUID showId);
}

