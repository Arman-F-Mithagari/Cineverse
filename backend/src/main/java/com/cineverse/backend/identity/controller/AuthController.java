
package com.cineverse.backend.identity.controller;

import com.cineverse.backend.common.response.ApiResponse;
import com.cineverse.backend.common.response.ApiResponseFactory;
import com.cineverse.backend.identity.dto.AuthResponse;
import com.cineverse.backend.identity.dto.LoginRequest;
import com.cineverse.backend.identity.dto.RegisterRequest;
import com.cineverse.backend.identity.service.AuthService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(
            @Valid @RequestBody RegisterRequest request) {

        AuthResponse authResponse = authService.register(request);

        ApiResponse<AuthResponse> response = ApiResponseFactory.success(
                "Registration successful",
                authResponse);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request) {

        AuthResponse authResponse = authService.login(request);

        ApiResponse<AuthResponse> response = ApiResponseFactory.success(
                "Login successful",
                authResponse);

        return ResponseEntity.ok(response);
    }

}