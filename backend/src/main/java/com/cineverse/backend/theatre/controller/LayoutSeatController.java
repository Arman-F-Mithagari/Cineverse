
package com.cineverse.backend.theatre.controller;

import com.cineverse.backend.identity.security.CustomUserDetails;
import com.cineverse.backend.theatre.dto.AddLayoutSeatRequest;
import com.cineverse.backend.theatre.dto.LayoutSeatResponse;
import com.cineverse.backend.theatre.entity.LayoutSeat;
import com.cineverse.backend.theatre.service.LayoutSeatService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/screens/{screenId}/layouts/{layoutId}/seats")
public class LayoutSeatController {

    private final LayoutSeatService layoutSeatService;

    public LayoutSeatController(LayoutSeatService layoutSeatService) {
        this.layoutSeatService = layoutSeatService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<LayoutSeatResponse> addSeatToLayout(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable UUID screenId,
            @PathVariable UUID layoutId,
            @Valid @RequestBody AddLayoutSeatRequest request) {

        LayoutSeat layoutSeat = layoutSeatService.addSeatToLayout(
                userDetails.getUserId(),
                screenId,
                layoutId,
                request.getSeatId(),
                request.getRowLabel(),
                request.getSeatNumber(),
                request.getPositionX(),
                request.getPositionY(),
                request.getRotation(),
                request.getSeatType());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new LayoutSeatResponse(layoutSeat));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<List<LayoutSeatResponse>> getSeatsByLayout(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable UUID screenId,
            @PathVariable UUID layoutId) {

        List<LayoutSeatResponse> seats = layoutSeatService.getSeatsByLayout(
                userDetails.getUserId(),
                screenId,
                layoutId).stream()
                .map(LayoutSeatResponse::new)
                .collect(Collectors.toList());

        return ResponseEntity.ok(seats);
    }

    @GetMapping("/row/{rowLabel}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<List<LayoutSeatResponse>> getSeatsByRow(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable UUID screenId,
            @PathVariable UUID layoutId,
            @PathVariable String rowLabel) {

        List<LayoutSeatResponse> seats = layoutSeatService.getSeatsByRow(
                userDetails.getUserId(),
                screenId,
                layoutId,
                rowLabel).stream()
                .map(LayoutSeatResponse::new)
                .collect(Collectors.toList());

        return ResponseEntity.ok(seats);
    }

    @DeleteMapping("/{seatId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<Void> removeSeatFromLayout(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable UUID screenId,
            @PathVariable UUID layoutId,
            @PathVariable UUID seatId) {

        layoutSeatService.removeSeatFromLayout(
                userDetails.getUserId(),
                screenId,
                layoutId,
                seatId);

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/bulk")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<List<LayoutSeatResponse>> addAllSeatsToLayout(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable UUID screenId,
            @PathVariable UUID layoutId) {

        List<LayoutSeatResponse> seats = layoutSeatService.addAllSeatsToLayout(
                userDetails.getUserId(),
                screenId,
                layoutId).stream()
                .map(LayoutSeatResponse::new)
                .collect(Collectors.toList());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(seats);
    }
}
