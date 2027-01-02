package com.cineverse.backend.identity.service;

import com.cineverse.backend.identity.dto.RegisterRequest;
import com.cineverse.backend.identity.entity.Role;
import com.cineverse.backend.identity.entity.User;
import com.cineverse.backend.identity.entity.UserRole;
import com.cineverse.backend.identity.repository.RoleRepository;
import com.cineverse.backend.identity.repository.UserRepository;
import com.cineverse.backend.identity.repository.UserRoleRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuthServiceRegistrationTests {

    private final UserRepository userRepository = mock(UserRepository.class);
    private final RoleRepository roleRepository = mock(RoleRepository.class);
    private final UserRoleRepository userRoleRepository = mock(UserRoleRepository.class);
    private final org.springframework.security.crypto.password.PasswordEncoder passwordEncoder =
            mock(org.springframework.security.crypto.password.PasswordEncoder.class);
    private final JwtService jwtService = mock(JwtService.class);

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(
                userRepository,
                roleRepository,
                userRoleRepository,
                passwordEncoder,
                jwtService);
    }

    @Test
    void registrationAlwaysCreatesUnscopedCustomerRole() {
        RegisterRequest request = new RegisterRequest(
                "Cineverse Customer",
                "customer@example.test",
                "5550100",
                "secure-password");
        Role customerRole = mock(Role.class);
        when(userRepository.existsByEmailIgnoreCase(request.email())).thenReturn(false);
        when(roleRepository.findByName("CUSTOMER")).thenReturn(Optional.of(customerRole));
        when(passwordEncoder.encode(request.password())).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(jwtService.generateAccessToken(isNull())).thenReturn("access-token");
        when(jwtService.getExpiration()).thenReturn(3600000L);

        authService.register(request);

        ArgumentCaptor<UserRole> userRoleCaptor = ArgumentCaptor.forClass(UserRole.class);
        verify(userRoleRepository).save(userRoleCaptor.capture());
        UserRole savedUserRole = userRoleCaptor.getValue();
        assertThat(savedUserRole.getRole()).isSameAs(customerRole);
        assertThat(savedUserRole.getChainId()).isNull();
        assertThat(savedUserRole.getTheatreId()).isNull();
        verify(roleRepository).findByName("CUSTOMER");
    }

    @Test
    void registrationRequestHasNoRoleOrTenantScopeFields() {
        assertThat(Arrays.stream(RegisterRequest.class.getRecordComponents())
                .map(component -> component.getName()))
                .containsExactly("name", "email", "phone", "password");
    }
}
