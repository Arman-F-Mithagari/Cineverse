
package com.cineverse.backend.show.controller;

import com.cineverse.backend.identity.security.CustomUserDetails;
import com.cineverse.backend.show.dto.CreateShowRequest;
import com.cineverse.backend.show.dto.ShowResponse;
import com.cineverse.backend.show.entity.Show;
import com.cineverse.backend.show.service.ShowService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/shows")
public class ShowController {

    private final ShowService showService;

    public ShowController(ShowService showService) {
        this.showService = showService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ShowResponse> createShow(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody CreateShowRequest request) {

        Show show = showService.createShow(
                userDetails.getUserId(),
                request.getMovieVersionId(),
                request.getScreenId(),
                request.getLayoutId(),
                request.getStartAt(),
                request.getEndAt());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new ShowResponse(show));
    }

    @GetMapping("/{showId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<ShowResponse> getShowById(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable UUID showId) {

        Show show = showService.getShowById(
                userDetails.getUserId(),
                showId);

        return ResponseEntity.ok(new ShowResponse(show));
    }

    @GetMapping("/screen/{screenId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<List<ShowResponse>> getShowsByScreen(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable UUID screenId) {

        List<ShowResponse> shows = showService.getShowsByScreen(
                        userDetails.getUserId(),
                        screenId)
                .stream()
                .map(ShowResponse::new)
                .toList();

        return ResponseEntity.ok(shows);
    }
}
