
package com.cineverse.backend.theatre.service;

import com.cineverse.backend.identity.service.TenantAuthorizationService;
import com.cineverse.backend.theatre.dto.CreateScreenRequest;
import com.cineverse.backend.theatre.dto.ScreenResponse;
import com.cineverse.backend.theatre.entity.Screen;
import com.cineverse.backend.theatre.entity.Theatre;
import com.cineverse.backend.theatre.repository.ScreenRepository;
import com.cineverse.backend.theatre.repository.TheatreRepository;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import org.springframework.http.HttpStatus;

import java.util.UUID;
import java.util.List;
import com.cineverse.backend.theatre.dto.UpdateScreenRequest;
import com.cineverse.backend.theatre.dto.UpdateScreenStatusRequest;

@Service
public class ScreenService {

    private final ScreenRepository screenRepository;
    private final TheatreRepository theatreRepository;
    private final TenantAuthorizationService tenantAuthorizationService;

    public ScreenService(
            ScreenRepository screenRepository,
            TheatreRepository theatreRepository,
            TenantAuthorizationService tenantAuthorizationService) {

        this.screenRepository = screenRepository;
        this.theatreRepository = theatreRepository;
        this.tenantAuthorizationService = tenantAuthorizationService;
    }

    @Transactional
    public ScreenResponse createScreen(UUID userId, CreateScreenRequest request) {

        Theatre theatre = theatreRepository.findById(request.theatreId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Theatre not found"));

        if (!"ACTIVE".equals(theatre.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Cannot add screens to an inactive or unavailable theatre.");
        }

        if (!tenantAuthorizationService.canAccessChain(
                userId, theatre.getChainId())) {
            throw new AccessDeniedException(
                    "You are not authorized to manage this theatre.");
        }

        if (screenRepository.existsByTheatreIdAndName(
                theatre.getTheatreId(), request.name())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A screen with this name already exists in the theatre.");
        }

        Screen screen = new Screen(
                theatre.getTheatreId(),
                theatre.getChainId(),
                request.name(),
                request.screenType());

        Screen savedScreen = screenRepository.save(screen);

        return new ScreenResponse(
                savedScreen.getScreenId(),
                savedScreen.getTheatreId(),
                savedScreen.getChainId(),
                savedScreen.getName(),
                savedScreen.getScreenType(),
                savedScreen.getStatus(),
                savedScreen.getCreatedAt());
    }

    @Transactional(readOnly = true)
    public List<ScreenResponse> getScreensByTheatre(
            UUID userId,
            UUID theatreId) {

        Theatre theatre = theatreRepository.findById(theatreId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Theatre not found"));

        if (!tenantAuthorizationService.canAccessChain(
                userId, theatre.getChainId())) {
            throw new AccessDeniedException(
                    "You are not authorized to view this theatre.");
        }

        return screenRepository.findAllByTheatreId(theatreId)
                .stream()
                .map(screen -> new ScreenResponse(
                        screen.getScreenId(),
                        screen.getTheatreId(),
                        screen.getChainId(),
                        screen.getName(),
                        screen.getScreenType(),
                        screen.getStatus(),
                        screen.getCreatedAt()))
                .toList();
    }

    @Transactional(readOnly = true)
    public ScreenResponse getScreenById(UUID userId, UUID screenId) {

        Screen screen = screenRepository.findById(screenId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Screen not found"));

        if (!tenantAuthorizationService.canAccessChain(
                userId, screen.getChainId())) {
            throw new AccessDeniedException(
                    "You are not authorized to access this screen.");
        }

        return new ScreenResponse(
                screen.getScreenId(),
                screen.getTheatreId(),
                screen.getChainId(),
                screen.getName(),
                screen.getScreenType(),
                screen.getStatus(),
                screen.getCreatedAt());
    }

    @Transactional
    public ScreenResponse updateScreen(
            UUID userId,
            UUID screenId,
            UpdateScreenRequest request) {

        Screen screen = screenRepository.findById(screenId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Screen not found"));

        if (!tenantAuthorizationService.canAccessChain(
                userId, screen.getChainId())) {
            throw new AccessDeniedException(
                    "You are not authorized to update this screen.");
        }

        if (request.name() == null || request.name().isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Screen name cannot be empty.");
        }

        if (screenRepository.existsByTheatreIdAndNameAndScreenIdNot(
                screen.getTheatreId(),
                request.name(),
                screenId)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "A screen with this name already exists in the theatre.");
        }

        screen.updateDetails(
                request.name(),
                request.screenType());

        Screen updatedScreen = screenRepository.save(screen);

        return new ScreenResponse(
                updatedScreen.getScreenId(),
                updatedScreen.getTheatreId(),
                updatedScreen.getChainId(),
                updatedScreen.getName(),
                updatedScreen.getScreenType(),
                updatedScreen.getStatus(),
                updatedScreen.getCreatedAt());
    }

    @Transactional
    public ScreenResponse updateScreenStatus(
            UUID userId,
            UUID screenId,
            UpdateScreenStatusRequest request) {

        Screen screen = screenRepository.findById(screenId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Screen not found"));

        if (!tenantAuthorizationService.canAccessChain(
                userId, screen.getChainId())) {
            throw new AccessDeniedException(
                    "You are not authorized to update this screen.");
        }

        String status = request.status();

        if (status == null ||
                !status.matches("ACTIVE|INACTIVE|UNDER_MAINTENANCE")) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid screen status.");
        }

        screen.updateStatus(status);

        Screen updatedScreen = screenRepository.save(screen);

        return new ScreenResponse(
                updatedScreen.getScreenId(),
                updatedScreen.getTheatreId(),
                updatedScreen.getChainId(),
                updatedScreen.getName(),
                updatedScreen.getScreenType(),
                updatedScreen.getStatus(),
                updatedScreen.getCreatedAt());
    }

    @Transactional
    public void deleteScreen(UUID userId, UUID screenId) {

        Screen screen = screenRepository.findById(screenId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Screen not found"));

        if (!tenantAuthorizationService.canAccessChain(
                userId, screen.getChainId())) {
            throw new AccessDeniedException(
                    "You are not authorized to delete this screen.");
        }

        screen.updateStatus("INACTIVE");

        screenRepository.save(screen);
    }
}
