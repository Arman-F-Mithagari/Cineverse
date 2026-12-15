
package com.cineverse.backend.theatre.service;

import com.cineverse.backend.identity.service.TenantAuthorizationService;
import com.cineverse.backend.theatre.dto.CreateTheatreRequest;
import com.cineverse.backend.theatre.dto.TheatreResponse;
import com.cineverse.backend.theatre.entity.Theatre;
import com.cineverse.backend.theatre.repository.TheatreRepository;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TheatreService {

    private final TheatreRepository theatreRepository;
    private final TenantAuthorizationService tenantAuthorizationService;

    public TheatreService(
            TheatreRepository theatreRepository,
            TenantAuthorizationService tenantAuthorizationService) {

        this.theatreRepository = theatreRepository;
        this.tenantAuthorizationService = tenantAuthorizationService;
    }

    @Transactional
    public TheatreResponse createTheatre(
            java.util.UUID userId,
            CreateTheatreRequest request) {

        // Check whether the user can access the requested chain
        boolean hasAccess = tenantAuthorizationService.canAccessChain(
                userId,
                request.chainId());

        if (!hasAccess) {
            throw new AccessDeniedException(
                    "You are not authorized to create a theatre in this chain.");
        }

        // Create theatre entity
        Theatre theatre = new Theatre(
                request.chainId(),
                request.name(),
                request.city(),
                request.address(),
                request.latitude(),
                request.longitude());

        // Save to database
        Theatre savedTheatre = theatreRepository.save(theatre);

        // Return response DTO
        return new TheatreResponse(
                savedTheatre.getTheatreId(),
                savedTheatre.getChainId(),
                savedTheatre.getName(),
                savedTheatre.getCity(),
                savedTheatre.getAddress(),
                savedTheatre.getLatitude(),
                savedTheatre.getLongitude(),
                savedTheatre.getStatus(),
                savedTheatre.getCreatedAt());
    }

    @Transactional(readOnly = true)
    public java.util.List<TheatreResponse> getTheatres(
            java.util.UUID userId,
            java.util.UUID chainId) {

        boolean hasAccess = tenantAuthorizationService.canAccessChain(userId, chainId);

        if (!hasAccess) {
            throw new AccessDeniedException(
                    "You are not authorized to access this chain.");
        }

        return theatreRepository.findAllByChainId(chainId)
                .stream()
                .map(theatre -> new TheatreResponse(
                        theatre.getTheatreId(),
                        theatre.getChainId(),
                        theatre.getName(),
                        theatre.getCity(),
                        theatre.getAddress(),
                        theatre.getLatitude(),
                        theatre.getLongitude(),
                        theatre.getStatus(),
                        theatre.getCreatedAt()))
                .toList();
    }

    @Transactional(readOnly = true)
    public TheatreResponse getTheatreById(
            java.util.UUID userId,
            java.util.UUID theatreId) {

        Theatre theatre = theatreRepository.findById(theatreId)
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.NOT_FOUND,
                        "Theatre not found"));

        boolean hasAccess = tenantAuthorizationService.canAccessChain(
                userId,
                theatre.getChainId());

        if (!hasAccess) {
            throw new AccessDeniedException(
                    "You are not authorized to access this theatre.");
        }

        return new TheatreResponse(
                theatre.getTheatreId(),
                theatre.getChainId(),
                theatre.getName(),
                theatre.getCity(),
                theatre.getAddress(),
                theatre.getLatitude(),
                theatre.getLongitude(),
                theatre.getStatus(),
                theatre.getCreatedAt());
    }

    @Transactional
    public TheatreResponse updateTheatre(
            java.util.UUID userId,
            java.util.UUID theatreId,
            com.cineverse.backend.theatre.dto.UpdateTheatreRequest request) {

        Theatre theatre = theatreRepository.findById(theatreId)
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.NOT_FOUND,
                        "Theatre not found"));

        boolean hasAccess = tenantAuthorizationService.canAccessChain(
                userId,
                theatre.getChainId());

        if (!hasAccess) {
            throw new AccessDeniedException(
                    "You are not authorized to update this theatre.");
        }

        theatre.updateDetails(
                request.name(),
                request.city(),
                request.address(),
                request.latitude(),
                request.longitude());

        Theatre updatedTheatre = theatreRepository.save(theatre);

        return new TheatreResponse(
                updatedTheatre.getTheatreId(),
                updatedTheatre.getChainId(),
                updatedTheatre.getName(),
                updatedTheatre.getCity(),
                updatedTheatre.getAddress(),
                updatedTheatre.getLatitude(),
                updatedTheatre.getLongitude(),
                updatedTheatre.getStatus(),
                updatedTheatre.getCreatedAt());
    }

    @Transactional
    public TheatreResponse updateTheatreStatus(
            java.util.UUID userId,
            java.util.UUID theatreId,
            com.cineverse.backend.theatre.dto.UpdateTheatreStatusRequest request) {

        Theatre theatre = theatreRepository.findById(theatreId)
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.NOT_FOUND,
                        "Theatre not found"));

        boolean hasAccess = tenantAuthorizationService.canAccessChain(
                userId,
                theatre.getChainId());

        if (!hasAccess) {
            throw new AccessDeniedException(
                    "You are not authorized to update this theatre's status.");
        }

        String status = request.status();

        if (!java.util.Set.of("ACTIVE", "INACTIVE", "UNDER_MAINTENANCE")
                .contains(status)) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST,
                    "Invalid theatre status.");
        }

        theatre.updateStatus(status);

        Theatre updatedTheatre = theatreRepository.save(theatre);

        return new TheatreResponse(
                updatedTheatre.getTheatreId(),
                updatedTheatre.getChainId(),
                updatedTheatre.getName(),
                updatedTheatre.getCity(),
                updatedTheatre.getAddress(),
                updatedTheatre.getLatitude(),
                updatedTheatre.getLongitude(),
                updatedTheatre.getStatus(),
                updatedTheatre.getCreatedAt());
    }

    @Transactional
    public void deleteTheatre(
            java.util.UUID userId,
            java.util.UUID theatreId) {

        Theatre theatre = theatreRepository.findById(theatreId)
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(
                        org.springframework.http.HttpStatus.NOT_FOUND,
                        "Theatre not found"));

        boolean hasAccess = tenantAuthorizationService.canAccessChain(
                userId,
                theatre.getChainId());

        if (!hasAccess) {
            throw new AccessDeniedException(
                    "You are not authorized to delete this theatre.");
        }

        theatre.deactivate();

        theatreRepository.save(theatre);
    }

}
