
package com.cineverse.backend.theatre.dto;

import java.time.Instant;
import java.util.UUID;

public record ScreenResponse(
        UUID screenId,
        UUID theatreId,
        UUID chainId,
        String name,
        String screenType,
        String status,
        Instant createdAt
) {
}

