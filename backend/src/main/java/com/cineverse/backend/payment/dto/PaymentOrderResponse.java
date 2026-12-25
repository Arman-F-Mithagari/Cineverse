package com.cineverse.backend.payment.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PaymentOrderResponse(
        UUID paymentId,
        UUID bookingId,
        String gateway,
        String gatewayReference,
        BigDecimal amount,
        String currency,
        String status,
        Instant createdAt
) {
}