
package com.cineverse.backend.identity.service;

import com.cineverse.backend.identity.dto.AuthResponse;
import com.cineverse.backend.identity.dto.RegisterRequest;
import com.cineverse.backend.identity.entity.User;
import com.cineverse.backend.identity.entity.Role;
import com.cineverse.backend.identity.entity.UserRole;
import com.cineverse.backend.identity.repository.UserRepository;
import com.cineverse.backend.identity.repository.RoleRepository;
import com.cineverse.backend.identity.repository.UserRoleRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.cineverse.backend.identity.dto.LoginRequest;

@Service
public class AuthService {

        private final UserRepository userRepository;
        private final RoleRepository roleRepository;
        private final UserRoleRepository userRoleRepository;
        private final PasswordEncoder passwordEncoder;
        private final JwtService jwtService;

        public AuthService(
                        UserRepository userRepository,
                        RoleRepository roleRepository,
                        UserRoleRepository userRoleRepository,
                        PasswordEncoder passwordEncoder,
                        JwtService jwtService) {

                this.userRepository = userRepository;
                this.roleRepository = roleRepository;
                this.userRoleRepository = userRoleRepository;
                this.passwordEncoder = passwordEncoder;
                this.jwtService = jwtService;
        }

        @Transactional
        public AuthResponse register(RegisterRequest request) {

                String email = request.email().trim().toLowerCase();

                if (userRepository.existsByEmailIgnoreCase(email)) {
                        throw new ResponseStatusException(
                                        HttpStatus.CONFLICT,
                                        "Email is already registered");
                }

                Role customerRole = roleRepository.findByName("CUSTOMER")
                                .orElseThrow(() -> new IllegalStateException(
                                                "CUSTOMER role not found"));

                User user = new User();

                user.setName(request.name().trim());
                user.setEmail(email);
                user.setPhone(request.phone());
                user.setPasswordHash(
                                passwordEncoder.encode(request.password()));

                User savedUser = userRepository.save(user);

                UserRole userRole = new UserRole(savedUser, customerRole);
                userRoleRepository.save(userRole);

                String accessToken = jwtService.generateAccessToken(savedUser.getUserId());

                return new AuthResponse(
                                savedUser.getUserId(),
                                savedUser.getName(),
                                savedUser.getEmail(),
                                accessToken,
                                "Bearer",
                                jwtService.getExpiration() / 1000);
        }

        public AuthResponse login(LoginRequest request) {

                String email = request.email().trim().toLowerCase();

                // Find user by email
                User user = userRepository.findByEmailIgnoreCase(email)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.UNAUTHORIZED,
                                                "Invalid email or password"));

                // Verify password
                if (!passwordEncoder.matches(
                                request.password(),
                                user.getPasswordHash())) {

                        throw new ResponseStatusException(
                                        HttpStatus.UNAUTHORIZED,
                                        "Invalid email or password");
                }

                // Check account status
                if (!"ACTIVE".equals(user.getStatus())) {
                        throw new ResponseStatusException(
                                        HttpStatus.FORBIDDEN,
                                        "Your account is not active");
                }

                // Generate JWT access token
                String accessToken = jwtService.generateAccessToken(user.getUserId());

                // Return authentication response
                return new AuthResponse(
                                user.getUserId(),
                                user.getName(),
                                user.getEmail(),
                                accessToken,
                                "Bearer",
                                jwtService.getExpiration() / 1000);
        }

}
