
package com.cineverse.backend.booking.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.UUID;

public record CreateBookingRequest(

        @NotNull(message = "Show ID is required")
        UUID showId,

        @NotEmpty(message = "Select at least one seat")
        @Size(max = 10, message = "You can select a maximum of 10 seats")
        List<@NotNull UUID> seatIds

) {
}

