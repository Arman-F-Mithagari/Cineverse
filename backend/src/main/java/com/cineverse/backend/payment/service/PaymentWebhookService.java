
package com.cineverse.backend.payment.service;

import com.cineverse.backend.booking.entity.Booking;
import com.cineverse.backend.booking.repository.BookingRepository;
import com.cineverse.backend.booking.service.BookingService;
import com.cineverse.backend.payment.dto.PaymentWebhookRequest;
import com.cineverse.backend.payment.entity.Payment;
import com.cineverse.backend.payment.entity.PaymentEvent;
import com.cineverse.backend.payment.repository.PaymentEventRepository;
import com.cineverse.backend.payment.repository.PaymentRepository;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;
import org.hibernate.exception.ConstraintViolationException;


import java.time.Instant;
import java.util.Locale;

@Service
public class PaymentWebhookService {

    private static final String GATEWAY = "MOCK";

    private final PaymentRepository paymentRepository;
    private final PaymentEventRepository paymentEventRepository;
    private final BookingRepository bookingRepository;
    private final BookingService bookingService;
    private final ObjectMapper objectMapper;
    private final TransactionTemplate transactionTemplate;

    public PaymentWebhookService(
            PaymentRepository paymentRepository,
            PaymentEventRepository paymentEventRepository,
            BookingRepository bookingRepository,
            BookingService bookingService,
            ObjectMapper objectMapper,
            PlatformTransactionManager transactionManager) {
        this.paymentRepository = paymentRepository;
        this.paymentEventRepository = paymentEventRepository;
        this.bookingRepository = bookingRepository;
        this.bookingService = bookingService;
        this.objectMapper = objectMapper;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
    }

    public String processMockEvent(PaymentWebhookRequest request) {

        try {
            return transactionTemplate.execute(
                    status -> processEventTransaction(request));

        } catch (DataIntegrityViolationException exception) {

            Throwable cause = exception;

            while (cause != null) {

                if (cause instanceof ConstraintViolationException violation) {

                    if ("payment_events_gateway_gateway_event_id_key"
                            .equals(violation.getConstraintName())) {
                        return "DUPLICATE";
                    }
                }

                cause = cause.getCause();
            }

            throw exception;
        }
    }

    private String processEventTransaction(
            PaymentWebhookRequest request) {
        String payload;

        try {
            payload = objectMapper.writeValueAsString(request);
        } catch (JsonProcessingException exception) {
            throw new IllegalArgumentException(
                    "Unable to serialize payment event", exception);
        }

        PaymentEvent event = paymentEventRepository
                .findByGatewayAndGatewayEventIdForUpdate(
                        GATEWAY,
                        request.gatewayEventId())
                .orElse(null);

        if (event != null) {
            if (Boolean.TRUE.equals(event.getProcessed())) {
                return "DUPLICATE";
            }

            try {
                var existingPayload = objectMapper.readTree(
                        event.getPayload());

                var incomingPayload = objectMapper.readTree(payload);

                if (!existingPayload.equals(incomingPayload)) {
                    return "EVENT_CONFLICT";
                }

            } catch (JsonProcessingException exception) {
                throw new IllegalStateException(
                        "Unable to compare payment event payloads",
                        exception);
            }

        } else {
            event = new PaymentEvent(
                    GATEWAY,
                    request.gatewayEventId(),
                    request.eventType(),
                    payload);

            event = paymentEventRepository.saveAndFlush(event);
        }

        var initialPayment = paymentRepository.findByGatewayAndGatewayReference(
                GATEWAY,
                request.gatewayReference());

        if (initialPayment.isEmpty()) {
            return "UNMATCHED";
        }

        Payment initial = initialPayment.get();

        Booking booking = bookingRepository.findByIdForUpdate(
                initial.getBookingId()).orElse(null);

        if (booking == null) {
            return "UNMATCHED";
        }

        Payment payment = paymentRepository.findByIdForUpdate(
                initial.getPaymentId()).orElse(null);

        if (payment == null) {
            return "UNMATCHED";
        }

        if (!GATEWAY.equals(payment.getGateway())
                || !request.gatewayReference().equals(
                        payment.getGatewayReference())) {
            return "UNMATCHED";
        }

        event.assignPayment(payment.getPaymentId());

        if (payment.getAmount().compareTo(request.amount()) != 0
                || !payment.getCurrency().trim().equalsIgnoreCase(
                        request.currency().trim())) {
            return "REQUIRES_REVIEW";
        }

        if (!"PENDING".equals(payment.getStatus())) {
            if ("SUCCESS".equals(payment.getStatus())) {
                event.markProcessed();
                return "ALREADY_SUCCESSFUL";
            }

            return "REQUIRES_REVIEW";
        }

        String eventType = request.eventType()
                .toUpperCase(Locale.ROOT);

        switch (eventType) {

            case "PAYMENT_SUCCESS" -> {

                if (!"PENDING_PAYMENT".equals(booking.getStatus())
                        || booking.getExpiresAt() == null
                        || !booking.getExpiresAt().isAfter(
                                Instant.now())) {
                    return "REQUIRES_RECONCILIATION";
                }

                bookingService.confirmBookingAfterPayment(
                        booking.getBookingId());

                payment.markSuccessful(
                        request.paymentMethod() == null
                                || request.paymentMethod().isBlank()
                                        ? "MOCK"
                                        : request.paymentMethod());
            }

            case "PAYMENT_FAILED" -> payment.markFailed();

            case "PAYMENT_CANCELLED" -> payment.markCancelled();

            default -> {
                return "UNSUPPORTED_EVENT";
            }
        }

        event.markProcessed();

        return "PROCESSED";
    }

}
