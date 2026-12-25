
package com.cineverse.backend.payment.service;

import com.cineverse.backend.booking.entity.Booking;
import com.cineverse.backend.booking.repository.BookingRepository;
import com.cineverse.backend.payment.dto.PaymentOrderResponse;
import com.cineverse.backend.payment.entity.Payment;
import com.cineverse.backend.payment.gateway.PaymentGateway;
import com.cineverse.backend.payment.repository.PaymentRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;
    private final PaymentGateway paymentGateway;

    public PaymentService(
            PaymentRepository paymentRepository,
            BookingRepository bookingRepository,
            PaymentGateway paymentGateway
    ) {
        this.paymentRepository = paymentRepository;
        this.bookingRepository = bookingRepository;
        this.paymentGateway = paymentGateway;
    }

    @Transactional
    public PaymentOrderResponse createPaymentOrder(
            UUID userId,
            UUID bookingId,
            String idempotencyKey
    ) {
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new IllegalArgumentException("Idempotency key is required");
        }

        // Return an existing payment for the same idempotency key.
        var existingPayment =
                paymentRepository.findByIdempotencyKey(idempotencyKey);

        if (existingPayment.isPresent()) {
            Payment payment = existingPayment.get();

            if (!payment.getBookingId().equals(bookingId)) {
                throw new IllegalStateException(
                        "Idempotency key is already used for another booking"
                );
            }

            return toResponse(payment);
        }

        // Lock booking before creating a payment.
        Booking booking = bookingRepository.findByIdForUpdate(bookingId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Booking not found"));

        if (!booking.getUserId().equals(userId)) {
            throw new IllegalStateException(
                    "You are not authorized to pay for this booking"
            );
        }

        if (!"PENDING_PAYMENT".equals(booking.getStatus())) {
            throw new IllegalStateException(
                    "Booking is not awaiting payment"
            );
        }

        if (booking.getExpiresAt() == null
                || !booking.getExpiresAt().isAfter(Instant.now())) {
            throw new IllegalStateException(
                    "Booking payment window has expired"
            );
        }

        // Do not create another payment while one is pending.
        List<Payment> previousPayments =
                paymentRepository.findAllByBookingIdOrderByCreatedAtDesc(
                        bookingId
                );

        for (Payment previousPayment : previousPayments) {
            if ("PENDING".equals(previousPayment.getStatus())) {
                return toResponse(previousPayment);
            }
        }

        // Amount and currency always come from the booking.
        Payment payment = new Payment(
                bookingId,
                paymentGateway.getGatewayName(),
                booking.getTotalAmount(),
                booking.getCurrency(),
                idempotencyKey
        );

        payment = paymentRepository.saveAndFlush(payment);

        String gatewayReference = paymentGateway.createOrder(
                payment.getPaymentId(),
                payment.getAmount(),
                payment.getCurrency()
        );

        payment.setGatewayReference(gatewayReference);

        payment = paymentRepository.save(payment);

        return toResponse(payment);
    }

    private PaymentOrderResponse toResponse(Payment payment) {
        return new PaymentOrderResponse(
                payment.getPaymentId(),
                payment.getBookingId(),
                payment.getGateway(),
                payment.getGatewayReference(),
                payment.getAmount(),
                payment.getCurrency(),
                payment.getStatus(),
                payment.getCreatedAt()
        );
    }
}
