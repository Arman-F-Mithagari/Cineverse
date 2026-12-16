package com.cineverse.backend.theatre.controller;

import com.cineverse.backend.identity.security.CustomUserDetails;
import com.cineverse.backend.theatre.service.ScreenService;
import com.cineverse.backend.theatre.dto.CreateScreenRequest;
import com.cineverse.backend.theatre.dto.ScreenResponse;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.util.UUID;
import java.util.List;

import com.cineverse.backend.theatre.dto.UpdateScreenRequest;
import com.cineverse.backend.theatre.dto.UpdateScreenStatusRequest;

@RestController
@RequestMapping("/api/v1/screens")
public class ScreenController {

    private final ScreenService screenService;

    public ScreenController(ScreenService screenService) {
        this.screenService = screenService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ScreenResponse> createScreen(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestBody CreateScreenRequest request) {

        ScreenResponse response = screenService.createScreen(
                userDetails.getUserId(),
                request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/theatre/{theatreId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<List<ScreenResponse>> getScreensByTheatre(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable UUID theatreId) {

        List<ScreenResponse> screens = screenService.getScreensByTheatre(
                userDetails.getUserId(),
                theatreId);

        return ResponseEntity.ok(screens);
    }

    @GetMapping("/{screenId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ScreenResponse> getScreenById(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable UUID screenId) {

        ScreenResponse response = screenService.getScreenById(
                userDetails.getUserId(),
                screenId);

        return ResponseEntity.ok(response);
    }

    @PutMapping("/{screenId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ScreenResponse> updateScreen(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable UUID screenId,
            @RequestBody UpdateScreenRequest request) {

        ScreenResponse response = screenService.updateScreen(
                userDetails.getUserId(),
                screenId,
                request);

        return ResponseEntity.ok(response);
    }

    @PatchMapping("/{screenId}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ScreenResponse> updateScreenStatus(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable UUID screenId,
            @RequestBody UpdateScreenStatusRequest request) {

        ScreenResponse response = screenService.updateScreenStatus(
                userDetails.getUserId(),
                screenId,
                request);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{screenId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<Void> deleteScreen(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable UUID screenId) {

        screenService.deleteScreen(
                userDetails.getUserId(),
                screenId);

        return ResponseEntity.noContent().build();
    }
}
