
package com.cineverse.backend.payment.controller;

import com.cineverse.backend.payment.dto.PaymentWebhookRequest;
import com.cineverse.backend.payment.service.PaymentWebhookService;

import jakarta.validation.Valid;

import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@Profile("dev")
@RequestMapping("/api/v1/webhooks/mock")
public class PaymentWebhookController {

    private final PaymentWebhookService paymentWebhookService;

    public PaymentWebhookController(
            PaymentWebhookService paymentWebhookService
    ) {
        this.paymentWebhookService = paymentWebhookService;
    }

    @PostMapping
    public ResponseEntity<Map<String, String>> receiveMockWebhook(
            @Valid @RequestBody PaymentWebhookRequest request
    ) {

        String result =
                paymentWebhookService.processMockEvent(request);

        return ResponseEntity.ok(
                Map.of(
                        "gateway", "MOCK",
                        "result", result
                )
        );
    }
}

