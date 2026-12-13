package com.cineverse.backend.common.controller;

import com.cineverse.backend.identity.security.CustomUserDetails;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TestAuthController {

    // Test: Any authenticated user
    @GetMapping("/api/v1/test/auth")
    public String testAuthentication(Authentication authentication) {

        CustomUserDetails userDetails =
                (CustomUserDetails) authentication.getPrincipal();

        return "Authenticated successfully! User ID: "
                + userDetails.getUserId()
                + " | Email: "
                + userDetails.getUsername()
                + " | Authorities: "
                + userDetails.getAuthorities();
    }

    // Test: Customer only
    @PreAuthorize("hasRole('CUSTOMER')")
    @GetMapping("/api/v1/test/customer")
    public String customerAccess() {
        return "Customer access granted!";
    }

    // Test: Admin only
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/api/v1/test/admin")
    public String adminAccess() {
        return "Admin access granted!";
    }

    // Test: Super Admin only
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @GetMapping("/api/v1/test/super-admin")
    public String superAdminAccess() {
        return "Super Admin access granted!";
    }
}
