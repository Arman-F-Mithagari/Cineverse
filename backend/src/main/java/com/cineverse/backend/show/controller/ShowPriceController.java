
package com.cineverse.backend.show.controller;

import com.cineverse.backend.identity.security.CustomUserDetails;
import com.cineverse.backend.show.dto.CreateShowPriceRequest;
import com.cineverse.backend.show.dto.ShowPriceResponse;
import com.cineverse.backend.show.entity.ShowPrice;
import com.cineverse.backend.show.service.ShowPriceService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/shows/{showId}/prices")
@PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
public class ShowPriceController {

    private final ShowPriceService showPriceService;

    public ShowPriceController(ShowPriceService showPriceService) {
        this.showPriceService = showPriceService;
    }

    @PostMapping
    public ResponseEntity<ShowPriceResponse> createPrice(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable UUID showId,
            @RequestParam String seatCategory,
            @Valid @RequestBody CreateShowPriceRequest request) {

        ShowPrice showPrice = showPriceService.createPrice(
                userDetails.getUserId(),
                showId,
                seatCategory,
                request.getPrice(),
                request.getCurrency()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ShowPriceResponse(showPrice));
    }

    @GetMapping
    public ResponseEntity<List<ShowPriceResponse>> getPricesByShow(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable UUID showId) {

        List<ShowPriceResponse> prices = showPriceService
                .getPricesByShow(userDetails.getUserId(), showId)
                .stream()
                .map(ShowPriceResponse::new)
                .toList();

        return ResponseEntity.ok(prices);
    }

    @PutMapping("/{seatCategory}")
    public ResponseEntity<ShowPriceResponse> updatePrice(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable UUID showId,
            @PathVariable String seatCategory,
            @Valid @RequestBody CreateShowPriceRequest request) {

        ShowPrice showPrice = showPriceService.updatePrice(
                userDetails.getUserId(),
                showId,
                seatCategory,
                request.getPrice(),
                request.getCurrency()
        );

        return ResponseEntity.ok(new ShowPriceResponse(showPrice));
    }

    @DeleteMapping("/{seatCategory}")
    public ResponseEntity<Void> deletePrice(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable UUID showId,
            @PathVariable String seatCategory) {

        showPriceService.deletePrice(
                userDetails.getUserId(),
                showId,
                seatCategory
        );

        return ResponseEntity.noContent().build();
    }
}

