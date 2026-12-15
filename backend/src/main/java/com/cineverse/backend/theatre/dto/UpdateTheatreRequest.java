package com.cineverse.backend.theatre.dto;

import java.math.BigDecimal;

public record UpdateTheatreRequest(
        String name,
        String city,
        String address,
        BigDecimal latitude,
        BigDecimal longitude
) {
}