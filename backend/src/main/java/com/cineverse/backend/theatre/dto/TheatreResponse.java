
package com.cineverse.backend.theatre.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record TheatreResponse(
        UUID theatreId,
        UUID chainId,
        String name,
        String city,
        String address,
        BigDecimal latitude,
        BigDecimal longitude,
        String status,
        Instant createdAt
) {
}
