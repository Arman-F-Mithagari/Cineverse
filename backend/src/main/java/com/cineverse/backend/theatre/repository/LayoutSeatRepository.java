package com.cineverse.backend.theatre.repository;

import com.cineverse.backend.theatre.entity.LayoutSeat;
import com.cineverse.backend.theatre.entity.LayoutSeatId;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface LayoutSeatRepository
        extends JpaRepository<LayoutSeat, LayoutSeatId> {

    List<LayoutSeat> findAllByLayoutId(UUID layoutId);


    List<LayoutSeat> findAllByLayoutIdOrderByRowLabelAscSeatNumberAsc(
            UUID layoutId
    );

    List<LayoutSeat> findAllByLayoutIdAndRowLabelOrderBySeatNumberAsc(
            UUID layoutId,
            String rowLabel
    );

    Optional<LayoutSeat> findByLayoutIdAndSeatId(
            UUID layoutId,
            UUID seatId
    );

    boolean existsByLayoutIdAndRowLabelAndSeatNumber(
            UUID layoutId,
            String rowLabel,
            Integer seatNumber
    );
}
