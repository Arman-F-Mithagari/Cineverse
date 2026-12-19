
package com.cineverse.backend.theatre.service;

import com.cineverse.backend.identity.service.TenantAuthorizationService;
import com.cineverse.backend.theatre.entity.Screen;
import com.cineverse.backend.theatre.entity.Seat;

import com.cineverse.backend.theatre.repository.ScreenRepository;
import com.cineverse.backend.theatre.repository.SeatRepository;
import com.cineverse.backend.theatre.dto.BulkCreateSeatsRequest;
import com.cineverse.backend.theatre.entity.SeatCategory;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class SeatService {

    private final SeatRepository seatRepository;
    private final ScreenRepository screenRepository;
    private final TenantAuthorizationService tenantAuthorizationService;

    public SeatService(
            SeatRepository seatRepository,
            ScreenRepository screenRepository,
            TenantAuthorizationService tenantAuthorizationService) {
        this.seatRepository = seatRepository;
        this.screenRepository = screenRepository;
        this.tenantAuthorizationService = tenantAuthorizationService;
    }

    private void verifyScreenAccess(UUID userId, UUID screenId) {

        Screen screen = screenRepository.findById(screenId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Screen not found"));

        if (!tenantAuthorizationService.canAccessChain(
                userId, screen.getChainId())) {

            throw new AccessDeniedException(
                    "You are not authorized to manage seats in this screen.");
        }
    }

    public List<Seat> getSeatsByScreen(UUID userId, UUID screenId) {

        verifyScreenAccess(userId, screenId);

        return seatRepository.findAllByScreenId(screenId);
    }

    public List<Seat> getActiveSeatsByScreen(UUID userId, UUID screenId) {

        verifyScreenAccess(userId, screenId);

        return seatRepository.findAllByScreenIdAndIsActiveTrue(screenId);
    }

    @Transactional
    public Seat createSeat(
            UUID userId,
            UUID screenId,
            String seatCode) {

        return createSeat(
                userId,
                screenId,
                seatCode,
                SeatCategory.STANDARD);
    }

    @Transactional
    public Seat createSeat(
            UUID userId,
            UUID screenId,
            String seatCode,
            SeatCategory category) {

        verifyScreenAccess(userId, screenId);

        if (seatRepository.existsByScreenIdAndSeatCode(
                screenId, seatCode)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Seat code already exists in this screen");
        }

        Seat seat = new Seat(screenId, seatCode);

        seat.updateCategory(
                category != null ? category : SeatCategory.STANDARD);

        return seatRepository.save(seat);
    }

    @Transactional
    public List<Seat> createSeats(
            UUID userId,
            UUID screenId,
            BulkCreateSeatsRequest request) {

        verifyScreenAccess(userId, screenId);

        List<Seat> seats = new ArrayList<>();
        Set<String> generatedSeatCodes = new HashSet<>();
        Set<String> rowLabels = new HashSet<>();

        // Load existing seat codes once.
        Set<String> existingSeatCodes = seatRepository
                .findAllByScreenId(screenId)
                .stream()
                .map(Seat::getSeatCode)
                .collect(Collectors.toSet());

        for (String row : request.getRowLabels()) {

            String normalizedRow = row.trim().toUpperCase(Locale.ROOT);

            if (normalizedRow.isEmpty()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Row labels cannot be empty");
            }

            if (!rowLabels.add(normalizedRow)) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Duplicate row label: " + normalizedRow);
            }

            for (int seatNumber = 1; seatNumber <= request.getSeatsPerRow(); seatNumber++) {

                String seatCode = normalizedRow + seatNumber;

                if (!generatedSeatCodes.add(seatCode)) {
                    throw new ResponseStatusException(
                            HttpStatus.BAD_REQUEST,
                            "Duplicate generated seat code: " + seatCode);
                }

                // Skip seats that already exist.
                if (existingSeatCodes.contains(seatCode)) {
                    continue;
                }

                Seat seat = new Seat(screenId, seatCode);

                seat.updateCategory(
                        request.getCategory() != null
                                ? request.getCategory()
                                : SeatCategory.STANDARD);

                seats.add(seat);
            }
        }

        return seatRepository.saveAll(seats);
    }

    @Transactional
    public Seat updateSeatCategory(
            UUID userId,
            UUID screenId,
            UUID seatId,
            SeatCategory category) {

        verifyScreenAccess(userId, screenId);

        Seat seat = seatRepository
                .findBySeatIdAndScreenId(seatId, screenId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Seat not found in this screen"));

        seat.updateCategory(category);

        return seatRepository.save(seat);
    }

    @Transactional
    public Seat deactivateSeat(
            UUID userId,
            UUID screenId,
            UUID seatId) {

        verifyScreenAccess(userId, screenId);

        Seat seat = seatRepository
                .findBySeatIdAndScreenId(seatId, screenId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Seat not found in this screen"));

        seat.deactivate();

        return seatRepository.save(seat);
    }

    @Transactional
    public Seat activateSeat(
            UUID userId,
            UUID screenId,
            UUID seatId) {

        verifyScreenAccess(userId, screenId);

        Seat seat = seatRepository
                .findBySeatIdAndScreenId(seatId, screenId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Seat not found in this screen"));

        seat.activate();

        return seatRepository.save(seat);
    }
}
