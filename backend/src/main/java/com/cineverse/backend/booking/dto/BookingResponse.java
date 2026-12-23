
package com.cineverse.backend.booking.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record BookingResponse(

        UUID bookingId,

        String bookingReference,

        UUID showId,

        List<UUID> seatIds,

        UUID holdToken,

        String status,

        BigDecimal subtotal,

        BigDecimal convenienceFee,

        BigDecimal totalAmount,

        String currency,

        Instant expiresAt

) {
}

