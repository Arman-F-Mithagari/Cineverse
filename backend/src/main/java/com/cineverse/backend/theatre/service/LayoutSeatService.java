package com.cineverse.backend.theatre.service;

import com.cineverse.backend.theatre.entity.Layout;
import com.cineverse.backend.theatre.entity.LayoutSeat;
import com.cineverse.backend.theatre.entity.Seat;

import com.cineverse.backend.theatre.repository.LayoutRepository;
import com.cineverse.backend.theatre.repository.LayoutSeatRepository;
import com.cineverse.backend.theatre.repository.SeatRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class LayoutSeatService {

    private final LayoutSeatRepository layoutSeatRepository;
    private final LayoutRepository layoutRepository;
    private final SeatRepository seatRepository;

    public LayoutSeatService(
            LayoutSeatRepository layoutSeatRepository,
            LayoutRepository layoutRepository,
            SeatRepository seatRepository) {
        this.layoutSeatRepository = layoutSeatRepository;
        this.layoutRepository = layoutRepository;
        this.seatRepository = seatRepository;
    }

    public List<LayoutSeat> getSeatsByLayout(UUID layoutId) {
        return layoutSeatRepository
                .findAllByLayoutIdOrderByRowLabelAscSeatNumberAsc(layoutId);
    }

    public List<LayoutSeat> getSeatsByRow(UUID layoutId, String rowLabel) {
        return layoutSeatRepository
                .findAllByLayoutIdAndRowLabelOrderBySeatNumberAsc(
                        layoutId,
                        rowLabel);
    }

    @Transactional
    public LayoutSeat addSeatToLayout(
            UUID screenId,
            UUID layoutId,
            UUID seatId,
            String rowLabel,
            Integer seatNumber,
            BigDecimal positionX,
            BigDecimal positionY,
            BigDecimal rotation,
            String seatType) {

        Layout layout = layoutRepository
                .findByLayoutIdAndScreenId(layoutId, screenId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Layout not found for this screen"));

        Seat seat = seatRepository
                .findBySeatIdAndScreenId(seatId, screenId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Seat not found in this screen"));

        if (!Boolean.TRUE.equals(seat.getIsActive())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot add an inactive seat to a layout");
        }

        if (layoutSeatRepository.existsByLayoutIdAndRowLabelAndSeatNumber(
                layoutId, rowLabel, seatNumber)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Seat number already exists in this row");
        }

        if (layoutSeatRepository.findByLayoutIdAndSeatId(
                layoutId, seatId).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Seat is already assigned to this layout");
        }

        LayoutSeat layoutSeat = new LayoutSeat(
                layout.getLayoutId(),
                screenId,
                seat.getSeatId(),
                rowLabel,
                seatNumber,
                positionX,
                positionY,
                rotation,
                seatType);

        return layoutSeatRepository.save(layoutSeat);
    }

    @Transactional
    public void removeSeatFromLayout(
            UUID screenId,
            UUID layoutId,
            UUID seatId) {

        layoutRepository.findByLayoutIdAndScreenId(layoutId, screenId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Layout not found for this screen"));

        LayoutSeat layoutSeat = layoutSeatRepository
                .findByLayoutIdAndSeatId(layoutId, seatId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Seat is not assigned to this layout"));

        layoutSeatRepository.delete(layoutSeat);
    }
}