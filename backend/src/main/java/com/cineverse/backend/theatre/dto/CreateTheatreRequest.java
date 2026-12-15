
package com.cineverse.backend.theatre.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateTheatreRequest(
        UUID chainId,
        String name,
        String city,
        String address,
        BigDecimal latitude,
        BigDecimal longitude
) {
}
