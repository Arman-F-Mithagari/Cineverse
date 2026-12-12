
package com.cineverse.backend.common.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;


import com.cineverse.backend.identity.security.CustomUserDetails;

@RestController
public class TestAuthController {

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
}