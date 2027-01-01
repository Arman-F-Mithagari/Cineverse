package com.cineverse.backend.payment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record PaymentWebhookRequest(

        @NotBlank
        String gatewayEventId,

        @NotBlank
        String gatewayReference,

        @NotBlank
        String eventType,

        @NotNull
        @Positive
        BigDecimal amount,

        @NotBlank
        String currency,

        String paymentMethod

) {
}