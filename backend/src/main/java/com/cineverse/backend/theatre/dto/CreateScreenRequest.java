
package com.cineverse.backend.theatre.dto;

import java.util.UUID;

public record CreateScreenRequest(
        UUID theatreId,
        String name,
        String screenType
) {
}

