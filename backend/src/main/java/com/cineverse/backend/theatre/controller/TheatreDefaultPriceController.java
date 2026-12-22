
package com.cineverse.backend.theatre.controller;

import com.cineverse.backend.identity.security.CustomUserDetails;
import com.cineverse.backend.theatre.dto.CreateTheatreDefaultPriceRequest;
import com.cineverse.backend.theatre.dto.TheatreDefaultPriceResponse;
import com.cineverse.backend.theatre.entity.TheatreDefaultPrice;
import com.cineverse.backend.theatre.service.TheatreDefaultPriceService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/theatres/{theatreId}/default-prices")
@PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
public class TheatreDefaultPriceController {

    private final TheatreDefaultPriceService priceService;

    public TheatreDefaultPriceController(
            TheatreDefaultPriceService priceService) {
        this.priceService = priceService;
    }

    @PostMapping
    public ResponseEntity<TheatreDefaultPriceResponse> createPrice(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable UUID theatreId,
            @RequestParam String seatCategory,
            @Valid @RequestBody CreateTheatreDefaultPriceRequest request) {

        TheatreDefaultPrice price = priceService.createPrice(
                userDetails.getUserId(),
                theatreId,
                seatCategory,
                request
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new TheatreDefaultPriceResponse(price));
    }

    @GetMapping
    public ResponseEntity<List<TheatreDefaultPriceResponse>> getPrices(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable UUID theatreId) {

        List<TheatreDefaultPriceResponse> prices = priceService
                .getPricesByTheatre(userDetails.getUserId(), theatreId)
                .stream()
                .map(TheatreDefaultPriceResponse::new)
                .toList();

        return ResponseEntity.ok(prices);
    }

    @PutMapping("/{seatCategory}")
    public ResponseEntity<TheatreDefaultPriceResponse> updatePrice(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable UUID theatreId,
            @PathVariable String seatCategory,
            @Valid @RequestBody CreateTheatreDefaultPriceRequest request) {

        TheatreDefaultPrice price = priceService.updatePrice(
                userDetails.getUserId(),
                theatreId,
                seatCategory,
                request
        );

        return ResponseEntity.ok(new TheatreDefaultPriceResponse(price));
    }

    @DeleteMapping("/{seatCategory}")
    public ResponseEntity<Void> deletePrice(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable UUID theatreId,
            @PathVariable String seatCategory) {

        priceService.deletePrice(
                userDetails.getUserId(),
                theatreId,
                seatCategory
        );

        return ResponseEntity.noContent().build();
    }
}

