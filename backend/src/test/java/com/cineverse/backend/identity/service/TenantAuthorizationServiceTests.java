package com.cineverse.backend.identity.service;

import com.cineverse.backend.identity.repository.UserRoleRepository;
import com.cineverse.backend.theatre.entity.Theatre;
import com.cineverse.backend.theatre.repository.TheatreRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TenantAuthorizationServiceTests {

    private final UserRoleRepository userRoleRepository = mock(UserRoleRepository.class);
    private final TheatreRepository theatreRepository = mock(TheatreRepository.class);

    private TenantAuthorizationService authorizationService;

    @BeforeEach
    void setUp() {
        authorizationService = new TenantAuthorizationService(
                userRoleRepository,
                theatreRepository);
    }

    @Test
    void adminCanAccessAssignedChain() {
        UUID userId = UUID.randomUUID();
        UUID chainId = UUID.randomUUID();
        when(userRoleRepository.existsByUser_UserIdAndRole_Name(userId, "SUPER_ADMIN"))
                .thenReturn(false);
        when(userRoleRepository.existsByUser_UserIdAndRole_NameAndChainId(
                userId, "ADMIN", chainId)).thenReturn(true);

        assertThat(authorizationService.canAccessChain(userId, chainId)).isTrue();

        verify(userRoleRepository).existsByUser_UserIdAndRole_NameAndChainId(
                userId, "ADMIN", chainId);
    }

    @Test
    void adminCannotAccessAnotherChain() {
        UUID userId = UUID.randomUUID();
        UUID otherChainId = UUID.randomUUID();
        when(userRoleRepository.existsByUser_UserIdAndRole_Name(userId, "SUPER_ADMIN"))
                .thenReturn(false);
        when(userRoleRepository.existsByUser_UserIdAndRole_NameAndChainId(
                userId, "ADMIN", otherChainId)).thenReturn(false);

        assertThat(authorizationService.canAccessChain(userId, otherChainId)).isFalse();

        verify(userRoleRepository).existsByUser_UserIdAndRole_NameAndChainId(
                userId, "ADMIN", otherChainId);
    }

    @Test
    void adminCanAccessDifferentTheatresAcrossAssignedChain() {
        UUID userId = UUID.randomUUID();
        UUID chainId = UUID.randomUUID();
        UUID firstTheatreId = UUID.randomUUID();
        UUID secondTheatreId = UUID.randomUUID();
        Theatre firstTheatre = theatreInChain(chainId);
        Theatre secondTheatre = theatreInChain(chainId);
        when(theatreRepository.findById(firstTheatreId)).thenReturn(Optional.of(firstTheatre));
        when(theatreRepository.findById(secondTheatreId)).thenReturn(Optional.of(secondTheatre));
        when(userRoleRepository.existsByUser_UserIdAndRole_Name(userId, "SUPER_ADMIN"))
                .thenReturn(false);
        when(userRoleRepository.existsByUser_UserIdAndRole_NameAndChainId(
                userId, "ADMIN", chainId)).thenReturn(true);

        assertThat(authorizationService.canAccessTheatre(userId, firstTheatreId)).isTrue();
        assertThat(authorizationService.canAccessTheatre(userId, secondTheatreId)).isTrue();

        verify(userRoleRepository, org.mockito.Mockito.times(2))
                .existsByUser_UserIdAndRole_NameAndChainId(userId, "ADMIN", chainId);
    }

    @Test
    void superAdminCanAccessAnyChainUsingRoleOnlyLookup() {
        UUID userId = UUID.randomUUID();
        UUID firstChainId = UUID.randomUUID();
        UUID secondChainId = UUID.randomUUID();
        when(userRoleRepository.existsByUser_UserIdAndRole_Name(userId, "SUPER_ADMIN"))
                .thenReturn(true);

        assertThat(authorizationService.canAccessChain(userId, firstChainId)).isTrue();
        assertThat(authorizationService.canAccessChain(userId, secondChainId)).isTrue();

        verify(userRoleRepository, org.mockito.Mockito.times(2))
                .existsByUser_UserIdAndRole_Name(userId, "SUPER_ADMIN");
        verify(userRoleRepository, never())
                .existsByUser_UserIdAndRole_NameAndChainId(userId, "ADMIN", firstChainId);
        verify(userRoleRepository, never())
                .existsByUser_UserIdAndRole_NameAndChainId(userId, "ADMIN", secondChainId);
    }

    @Test
    void superAdminCanAccessAnyTheatreUsingRoleOnlyLookup() {
        UUID userId = UUID.randomUUID();
        UUID theatreId = UUID.randomUUID();
        UUID chainId = UUID.randomUUID();
        when(theatreRepository.findById(theatreId))
                .thenReturn(Optional.of(theatreInChain(chainId)));
        when(userRoleRepository.existsByUser_UserIdAndRole_Name(userId, "SUPER_ADMIN"))
                .thenReturn(true);

        assertThat(authorizationService.canAccessTheatre(userId, theatreId)).isTrue();

        verify(userRoleRepository).existsByUser_UserIdAndRole_Name(userId, "SUPER_ADMIN");
        verify(userRoleRepository, never())
                .existsByUser_UserIdAndRole_NameAndChainId(userId, "ADMIN", chainId);
        verify(userRoleRepository, never())
                .existsByUser_UserIdAndRole_NameAndTheatreId(userId, "STAFF", theatreId);
    }

    @Test
    void staffCanAccessAssignedTheatre() {
        UUID userId = UUID.randomUUID();
        UUID theatreId = UUID.randomUUID();
        UUID chainId = UUID.randomUUID();
        when(theatreRepository.findById(theatreId))
                .thenReturn(Optional.of(theatreInChain(chainId)));
        when(userRoleRepository.existsByUser_UserIdAndRole_Name(userId, "SUPER_ADMIN"))
                .thenReturn(false);
        when(userRoleRepository.existsByUser_UserIdAndRole_NameAndChainId(
                userId, "ADMIN", chainId)).thenReturn(false);
        when(userRoleRepository.existsByUser_UserIdAndRole_NameAndTheatreId(
                userId, "STAFF", theatreId)).thenReturn(true);

        assertThat(authorizationService.canAccessTheatre(userId, theatreId)).isTrue();

        verify(userRoleRepository).existsByUser_UserIdAndRole_NameAndTheatreId(
                userId, "STAFF", theatreId);
    }

    @Test
    void staffCannotAccessUnassignedTheatre() {
        UUID userId = UUID.randomUUID();
        UUID requestedTheatreId = UUID.randomUUID();
        UUID assignedTheatreId = UUID.randomUUID();
        UUID chainId = UUID.randomUUID();
        when(theatreRepository.findById(requestedTheatreId))
                .thenReturn(Optional.of(theatreInChain(chainId)));
        when(userRoleRepository.existsByUser_UserIdAndRole_Name(userId, "SUPER_ADMIN"))
                .thenReturn(false);
        when(userRoleRepository.existsByUser_UserIdAndRole_NameAndChainId(
                userId, "ADMIN", chainId)).thenReturn(false);
        when(userRoleRepository.existsByUser_UserIdAndRole_NameAndTheatreId(
                userId, "STAFF", requestedTheatreId)).thenReturn(false);

        assertThat(authorizationService.canAccessTheatre(userId, requestedTheatreId)).isFalse();

        verify(userRoleRepository).existsByUser_UserIdAndRole_NameAndTheatreId(
                userId, "STAFF", requestedTheatreId);
        verify(userRoleRepository, never())
                .existsByUser_UserIdAndRole_NameAndTheatreId(userId, "STAFF", assignedTheatreId);
    }

    @Test
    void staffWithoutTheatreAssignmentCannotAccessTheatre() {
        UUID userId = UUID.randomUUID();
        UUID theatreId = UUID.randomUUID();
        UUID chainId = UUID.randomUUID();
        when(theatreRepository.findById(theatreId))
                .thenReturn(Optional.of(theatreInChain(chainId)));
        when(userRoleRepository.existsByUser_UserIdAndRole_Name(userId, "SUPER_ADMIN"))
                .thenReturn(false);
        when(userRoleRepository.existsByUser_UserIdAndRole_NameAndChainId(
                userId, "ADMIN", chainId)).thenReturn(false);
        when(userRoleRepository.existsByUser_UserIdAndRole_NameAndTheatreId(
                userId, "STAFF", theatreId)).thenReturn(false);

        assertThat(authorizationService.canAccessTheatre(userId, theatreId)).isFalse();

        verify(userRoleRepository).existsByUser_UserIdAndRole_NameAndTheatreId(
                userId, "STAFF", theatreId);
    }

    private Theatre theatreInChain(UUID chainId) {
        return new Theatre(chainId, "Test theatre", "Test city", "Test address", null, null);
    }
}
