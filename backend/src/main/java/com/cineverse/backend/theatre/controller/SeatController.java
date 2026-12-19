
package com.cineverse.backend.theatre.controller;

import com.cineverse.backend.identity.security.CustomUserDetails;
import com.cineverse.backend.theatre.dto.CreateSeatRequest;
import com.cineverse.backend.theatre.dto.SeatResponse;
import com.cineverse.backend.theatre.entity.Seat;
import com.cineverse.backend.theatre.service.SeatService;
import com.cineverse.backend.theatre.dto.BulkCreateSeatsRequest;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import com.cineverse.backend.theatre.dto.UpdateSeatCategoryRequest;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/screens/{screenId}/seats")
public class SeatController {

        private final SeatService seatService;

        public SeatController(SeatService seatService) {
                this.seatService = seatService;
        }

        @PostMapping
        @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
        public ResponseEntity<SeatResponse> createSeat(
                        @AuthenticationPrincipal CustomUserDetails userDetails,
                        @PathVariable UUID screenId,
                        @Valid @RequestBody CreateSeatRequest request) {

                Seat seat = seatService.createSeat(
                                userDetails.getUserId(),
                                screenId,
                                request.getSeatCode(),
                                request.getCategory());

                return ResponseEntity.status(HttpStatus.CREATED)
                                .body(new SeatResponse(seat));
        }

        @PostMapping("/bulk")
        @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
        public ResponseEntity<List<SeatResponse>> createSeats(
                        @AuthenticationPrincipal CustomUserDetails userDetails,
                        @PathVariable UUID screenId,
                        @Valid @RequestBody BulkCreateSeatsRequest request) {

                List<SeatResponse> seats = seatService.createSeats(
                                userDetails.getUserId(),
                                screenId,
                                request).stream()
                                .map(SeatResponse::new)
                                .collect(Collectors.toList());

                return ResponseEntity.status(HttpStatus.CREATED)
                                .body(seats);
        }

        @GetMapping
        @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
        public ResponseEntity<List<SeatResponse>> getSeatsByScreen(
                        @AuthenticationPrincipal CustomUserDetails userDetails,
                        @PathVariable UUID screenId) {

                List<SeatResponse> seats = seatService.getSeatsByScreen(
                                userDetails.getUserId(),
                                screenId).stream()
                                .map(SeatResponse::new)
                                .collect(Collectors.toList());

                return ResponseEntity.ok(seats);
        }

        @GetMapping("/active")
        @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
        public ResponseEntity<List<SeatResponse>> getActiveSeatsByScreen(
                        @AuthenticationPrincipal CustomUserDetails userDetails,
                        @PathVariable UUID screenId) {

                List<SeatResponse> seats = seatService.getActiveSeatsByScreen(
                                userDetails.getUserId(),
                                screenId).stream()
                                .map(SeatResponse::new)
                                .collect(Collectors.toList());

                return ResponseEntity.ok(seats);
        }

        @PatchMapping("/{seatId}/category")
        @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
        public ResponseEntity<SeatResponse> updateSeatCategory(
                        @AuthenticationPrincipal CustomUserDetails userDetails,
                        @PathVariable UUID screenId,
                        @PathVariable UUID seatId,
                        @Valid @RequestBody UpdateSeatCategoryRequest request) {

                Seat seat = seatService.updateSeatCategory(
                                userDetails.getUserId(),
                                screenId,
                                seatId,
                                request.getCategory());

                return ResponseEntity.ok(new SeatResponse(seat));
        }

        @PatchMapping("/{seatId}/deactivate")
        @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
        public ResponseEntity<SeatResponse> deactivateSeat(
                        @AuthenticationPrincipal CustomUserDetails userDetails,
                        @PathVariable UUID screenId,
                        @PathVariable UUID seatId) {

                Seat seat = seatService.deactivateSeat(
                                userDetails.getUserId(),
                                screenId,
                                seatId);

                return ResponseEntity.ok(new SeatResponse(seat));
        }

        @PatchMapping("/{seatId}/activate")
        @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
        public ResponseEntity<SeatResponse> activateSeat(
                        @AuthenticationPrincipal CustomUserDetails userDetails,
                        @PathVariable UUID screenId,
                        @PathVariable UUID seatId) {

                Seat seat = seatService.activateSeat(
                                userDetails.getUserId(),
                                screenId,
                                seatId);

                return ResponseEntity.ok(new SeatResponse(seat));
        }
}
