
package com.cineverse.backend.identity.service;

import java.util.UUID;

import org.springframework.stereotype.Service;

import com.cineverse.backend.identity.repository.UserRoleRepository;
import com.cineverse.backend.theatre.entity.Theatre;
import com.cineverse.backend.theatre.repository.TheatreRepository;

@Service
public class TenantAuthorizationService {

    private final UserRoleRepository userRoleRepository;
    private final TheatreRepository theatreRepository;

    public TenantAuthorizationService(
            UserRoleRepository userRoleRepository,
            TheatreRepository theatreRepository) {
        this.userRoleRepository = userRoleRepository;
        this.theatreRepository = theatreRepository;
    }

    public boolean canAccessChain(UUID userId, UUID chainId) {

        // Super Admin can access every chain
        if (userRoleRepository.existsByUser_UserIdAndRole_Name(
                userId, "SUPER_ADMIN")) {
            return true;
        }

        // Admin can access only their assigned chain
        return userRoleRepository.existsByUser_UserIdAndRole_NameAndChainId(
                userId, "ADMIN", chainId);
    }

    public boolean canAccessTheatre(UUID userId, UUID theatreId) {

        // Find the theatre
        Theatre theatre = theatreRepository
                .findById(theatreId)
                .orElse(null);

        if (theatre == null) {
            return false;
        }

        // Super Admin can access every theatre
        if (userRoleRepository.existsByUser_UserIdAndRole_Name(
                userId, "SUPER_ADMIN")) {
            return true;
        }

        // Admin can access theatres belonging to their chain
        if (canAccessChain(userId, theatre.getChainId())) {
            return true;
        }

        // Staff can access only their assigned theatre
        return userRoleRepository.existsByUser_UserIdAndRole_NameAndTheatreId(
                userId, "STAFF", theatreId);
    }
}
