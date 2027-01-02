
package com.cineverse.backend.common.controller;

import java.util.UUID;

import com.cineverse.backend.identity.security.CustomUserDetails;
import com.cineverse.backend.identity.service.TenantAuthorizationService;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.context.annotation.Profile;
import org.springframework.web.bind.annotation.RestController;

@Profile({"dev", "test"})
@RestController
public class TestAuthController {

    private final TenantAuthorizationService tenantAuthorizationService;

    public TestAuthController(
            TenantAuthorizationService tenantAuthorizationService) {
        this.tenantAuthorizationService = tenantAuthorizationService;
    }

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

    // Test: Chain-level authorization
    @PreAuthorize("@tenantAuthorizationService.canAccessChain(authentication.principal.userId, #chainId)")
    @GetMapping("/api/v1/test/chain")
    public String chainAccess(@RequestParam UUID chainId) {
        return "Chain access granted!";
    }

    // Test: Theatre-level authorization
    @PreAuthorize("@tenantAuthorizationService.canAccessTheatre(authentication.principal.userId, #theatreId)")
    @GetMapping("/api/v1/test/theatre")
    public String theatreAccess(@RequestParam UUID theatreId) {
        return "Theatre access granted!";
    }
}
