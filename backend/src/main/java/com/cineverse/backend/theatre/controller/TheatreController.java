
package com.cineverse.backend.theatre.controller;

import java.util.UUID;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import com.cineverse.backend.identity.security.CustomUserDetails;
import com.cineverse.backend.theatre.dto.CreateTheatreRequest;
import com.cineverse.backend.theatre.dto.TheatreResponse;
import com.cineverse.backend.theatre.dto.UpdateTheatreRequest;
import com.cineverse.backend.theatre.service.TheatreService;
import com.cineverse.backend.theatre.dto.UpdateTheatreStatusRequest;

@RestController
@RequestMapping("/api/v1/theatres")
public class TheatreController {

    private final TheatreService theatreService;

    public TheatreController(TheatreService theatreService) {
        this.theatreService = theatreService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public TheatreResponse createTheatre(
            @RequestBody CreateTheatreRequest request,
            Authentication authentication) {

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

        UUID userId = userDetails.getUserId();

        return theatreService.createTheatre(userId, request);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<List<TheatreResponse>> getTheatres(
            @RequestParam UUID chainId,
            Authentication authentication) {

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

        UUID userId = userDetails.getUserId();

        List<TheatreResponse> theatres = theatreService.getTheatres(userId, chainId);

        return ResponseEntity.ok(theatres);
    }

    @GetMapping("/{theatreId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<TheatreResponse> getTheatreById(
            @PathVariable UUID theatreId,
            Authentication authentication) {

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

        UUID userId = userDetails.getUserId();

        TheatreResponse theatre = theatreService.getTheatreById(userId, theatreId);

        return ResponseEntity.ok(theatre);
    }

    @PutMapping("/{theatreId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<TheatreResponse> updateTheatre(
            @PathVariable UUID theatreId,
            @RequestBody UpdateTheatreRequest request,
            Authentication authentication) {

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

        UUID userId = userDetails.getUserId();

        TheatreResponse updatedTheatre = theatreService.updateTheatre(userId, theatreId, request);

        return ResponseEntity.ok(updatedTheatre);
    }

    @PatchMapping("/{theatreId}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<TheatreResponse> updateTheatreStatus(
            @PathVariable UUID theatreId,
            @RequestBody UpdateTheatreStatusRequest request,
            Authentication authentication) {

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

        UUID userId = userDetails.getUserId();

        TheatreResponse updatedTheatre = theatreService.updateTheatreStatus(userId, theatreId, request);

        return ResponseEntity.ok(updatedTheatre);
    }

    @DeleteMapping("/{theatreId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<Void> deleteTheatre(
            @PathVariable UUID theatreId,
            Authentication authentication) {

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

        UUID userId = userDetails.getUserId();

        theatreService.deleteTheatre(userId, theatreId);

        return ResponseEntity.noContent().build();
    }

}
