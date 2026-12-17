package com.cineverse.backend.theatre.service;

import com.cineverse.backend.theatre.entity.Seat;
import com.cineverse.backend.theatre.repository.SeatRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
@Transactional(readOnly = true)
public class SeatService {

    private final SeatRepository seatRepository;

    public SeatService(SeatRepository seatRepository) {
        this.seatRepository = seatRepository;
    }

    public List<Seat> getSeatsByScreen(UUID screenId) {
        return seatRepository.findAllByScreenId(screenId);
    }

    public List<Seat> getActiveSeatsByScreen(UUID screenId) {
        return seatRepository.findAllByScreenIdAndIsActiveTrue(screenId);
    }

    @Transactional
    public Seat createSeat(UUID screenId, String seatCode) {

        if (seatRepository.existsByScreenIdAndSeatCode(screenId, seatCode)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Seat code already exists in this screen");
        }

        Seat seat = new Seat(screenId, seatCode);

        return seatRepository.save(seat);
    }

    @Transactional
    public Seat deactivateSeat(UUID screenId, UUID seatId) {

        Seat seat = seatRepository
                .findBySeatIdAndScreenId(seatId, screenId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Seat not found in this screen"));

        seat.deactivate();

        return seatRepository.save(seat);
    }

    @Transactional
    public Seat activateSeat(UUID screenId, UUID seatId) {

        Seat seat = seatRepository
                .findBySeatIdAndScreenId(seatId, screenId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Seat not found in this screen"));

        seat.activate();

        return seatRepository.save(seat);
    }
}