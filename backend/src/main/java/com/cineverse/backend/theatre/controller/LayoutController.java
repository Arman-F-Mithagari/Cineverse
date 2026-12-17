
package com.cineverse.backend.theatre.controller;

import com.cineverse.backend.identity.security.CustomUserDetails;
import com.cineverse.backend.theatre.dto.CreateLayoutRequest;
import com.cineverse.backend.theatre.dto.LayoutResponse;
import com.cineverse.backend.theatre.entity.Layout;
import com.cineverse.backend.theatre.service.LayoutService;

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
@RequestMapping("/api/v1/screens/{screenId}/layouts")
public class LayoutController {

    private final LayoutService layoutService;

    public LayoutController(LayoutService layoutService) {
        this.layoutService = layoutService;
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<LayoutResponse> createLayout(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable UUID screenId,
            @Valid @RequestBody CreateLayoutRequest request) {

        Layout layout = layoutService.createLayout(
                userDetails.getUserId(),
                screenId,
                request.getLayoutConfig(),
                request.getModelUrl()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(new LayoutResponse(layout));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<List<LayoutResponse>> getLayoutsByScreen(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable UUID screenId) {

        List<LayoutResponse> layouts = layoutService.getLayoutsByScreen(
                userDetails.getUserId(),
                screenId
        ).stream()
                .map(LayoutResponse::new)
                .collect(Collectors.toList());

        return ResponseEntity.ok(layouts);
    }

    @GetMapping("/active")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<LayoutResponse> getActiveLayout(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable UUID screenId) {

        Layout layout = layoutService.getActiveLayout(
                userDetails.getUserId(),
                screenId
        );

        return ResponseEntity.ok(new LayoutResponse(layout));
    }

    @GetMapping("/{layoutId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<LayoutResponse> getLayoutById(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable UUID screenId,
            @PathVariable UUID layoutId) {

        Layout layout = layoutService.getLayoutById(
                userDetails.getUserId(),
                screenId,
                layoutId
        );

        return ResponseEntity.ok(new LayoutResponse(layout));
    }

    @PatchMapping("/{layoutId}/activate")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    public ResponseEntity<LayoutResponse> activateLayout(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable UUID screenId,
            @PathVariable UUID layoutId) {

        Layout layout = layoutService.activateLayout(
                userDetails.getUserId(),
                screenId,
                layoutId
        );

        return ResponseEntity.ok(new LayoutResponse(layout));
    }
}
