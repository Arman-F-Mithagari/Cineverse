
package com.cineverse.backend.payment.controller;

import com.cineverse.backend.identity.security.CustomUserDetails;
import com.cineverse.backend.payment.dto.PaymentOrderResponse;
import com.cineverse.backend.payment.service.PaymentService;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.context.annotation.Profile;

import java.util.UUID;

@Profile("dev")
@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping("/orders")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<PaymentOrderResponse> createPaymentOrder(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestParam @NotNull UUID bookingId,
            @RequestHeader("Idempotency-Key") @NotBlank String idempotencyKey
    ) {
        PaymentOrderResponse response =
                paymentService.createPaymentOrder(
                        userDetails.getUserId(),
                        bookingId,
                        idempotencyKey
                );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/{paymentId}/simulate/success")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<PaymentOrderResponse> simulateSuccess(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable UUID paymentId
    ) {
        return ResponseEntity.ok(
                paymentService.simulateSuccess(
                        userDetails.getUserId(),
                        paymentId
                )
        );
    }

    @PostMapping("/{paymentId}/simulate/failure")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<PaymentOrderResponse> simulateFailure(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable UUID paymentId
    ) {
        return ResponseEntity.ok(
                paymentService.simulateFailure(
                        userDetails.getUserId(),
                        paymentId
                )
        );
    }

    @PostMapping("/{paymentId}/simulate/cancellation")
    @PreAuthorize("hasRole('CUSTOMER')")
    public ResponseEntity<PaymentOrderResponse> simulateCancellation(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @PathVariable UUID paymentId
    ) {
        return ResponseEntity.ok(
                paymentService.simulateCancellation(
                        userDetails.getUserId(),
                        paymentId
                )
        );
    }
}
