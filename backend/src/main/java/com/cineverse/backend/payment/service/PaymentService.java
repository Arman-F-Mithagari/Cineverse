
package com.cineverse.backend.payment.service;

import com.cineverse.backend.booking.entity.Booking;
import com.cineverse.backend.booking.repository.BookingRepository;
import com.cineverse.backend.booking.service.BookingService;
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
        private final BookingService bookingService;
        private final PaymentGateway paymentGateway;

        public PaymentService(
                        PaymentRepository paymentRepository,
                        BookingRepository bookingRepository,
                        BookingService bookingService,
                        PaymentGateway paymentGateway) {
                this.paymentRepository = paymentRepository;
                this.bookingRepository = bookingRepository;
                this.bookingService = bookingService;
                this.paymentGateway = paymentGateway;
        }

        @Transactional
        public PaymentOrderResponse createPaymentOrder(
                        UUID userId,
                        UUID bookingId,
                        String idempotencyKey) {
                if (idempotencyKey == null || idempotencyKey.isBlank()) {
                        throw new IllegalArgumentException("Idempotency key is required");
                }

                if (idempotencyKey.length() > 150) {
                        throw new IllegalArgumentException("Idempotency key is too long");
                }

                var existingPayment = paymentRepository.findByIdempotencyKey(idempotencyKey);

                if (existingPayment.isPresent()) {
                        Payment payment = existingPayment.get();

                        if (!payment.getBookingId().equals(bookingId)) {
                                throw new IllegalStateException(
                                                "Idempotency key is already used for another booking");
                        }

                        Booking existingBooking = bookingRepository.findById(bookingId)
                                        .orElseThrow(() -> new IllegalArgumentException("Booking not found"));

                        if (!existingBooking.getUserId().equals(userId)) {
                                throw new IllegalStateException(
                                                "You are not authorized to access this payment");
                        }

                        return toResponse(payment);
                }

                Booking booking = bookingRepository.findByIdForUpdate(bookingId)
                                .orElseThrow(() -> new IllegalArgumentException("Booking not found"));

                if (!booking.getUserId().equals(userId)) {
                        throw new IllegalStateException(
                                        "You are not authorized to pay for this booking");
                }

                validatePendingBooking(booking);

                List<Payment> previousPayments = paymentRepository.findAllByBookingIdOrderByCreatedAtDesc(
                                bookingId);

                for (Payment previousPayment : previousPayments) {
                        if ("PENDING".equals(previousPayment.getStatus())) {

                                if (!previousPayment.getIdempotencyKey()
                                                .equals(idempotencyKey)) {
                                        throw new IllegalStateException(
                                                        "A pending payment already exists for this booking "
                                                                        + "with a different idempotency key");
                                }

                                return toResponse(previousPayment);
                        }
                }

                Payment payment = new Payment(
                                bookingId,
                                paymentGateway.getGatewayName(),
                                booking.getTotalAmount(),
                                booking.getCurrency(),
                                idempotencyKey);

                payment = paymentRepository.saveAndFlush(payment);

                String gatewayReference = paymentGateway.createOrder(
                                payment.getPaymentId(),
                                payment.getAmount(),
                                payment.getCurrency());

                payment.setGatewayReference(gatewayReference);

                payment = paymentRepository.save(payment);

                return toResponse(payment);
        }

        @Transactional
        public PaymentOrderResponse simulateSuccess(
                        UUID userId,
                        UUID paymentId) {
                Payment initialPayment = paymentRepository.findById(paymentId)
                                .orElseThrow(() -> new IllegalArgumentException("Payment not found"));

                Booking booking = getOwnedBooking(
                                initialPayment.getBookingId(),
                                userId);

                Payment payment = paymentRepository.findByIdForUpdate(paymentId)
                                .orElseThrow(() -> new IllegalArgumentException("Payment not found"));

                if ("SUCCESS".equals(payment.getStatus())) {
                        return toResponse(payment);
                }

                validatePendingBooking(booking);

                if (!"PENDING".equals(payment.getStatus())) {
                        throw new IllegalStateException(
                                        "Only pending payments can succeed");
                }

                if (!payment.getBookingId().equals(booking.getBookingId())) {
                        throw new IllegalStateException("Payment booking mismatch");
                }

                bookingService.confirmBookingAfterPayment(
                                booking.getBookingId());

                payment.markSuccessful("MOCK");

                return toResponse(payment);
        }

        @Transactional
        public PaymentOrderResponse simulateFailure(
                        UUID userId,
                        UUID paymentId) {
                Payment initialPayment = paymentRepository.findById(paymentId)
                                .orElseThrow(() -> new IllegalArgumentException("Payment not found"));

                Booking booking = getOwnedBooking(
                                initialPayment.getBookingId(),
                                userId);

                Payment payment = paymentRepository.findByIdForUpdate(paymentId)
                                .orElseThrow(() -> new IllegalArgumentException("Payment not found"));

                validatePendingBooking(booking);

                if (!"PENDING".equals(payment.getStatus())) {
                        throw new IllegalStateException(
                                        "Only pending payments can fail");
                }

                payment.markFailed();

                return toResponse(payment);
        }

        @Transactional
        public PaymentOrderResponse simulateCancellation(
                        UUID userId,
                        UUID paymentId) {
                Payment initialPayment = paymentRepository.findById(paymentId)
                                .orElseThrow(() -> new IllegalArgumentException("Payment not found"));

                Booking booking = getOwnedBooking(
                                initialPayment.getBookingId(),
                                userId);

                Payment payment = paymentRepository.findByIdForUpdate(paymentId)
                                .orElseThrow(() -> new IllegalArgumentException("Payment not found"));

                validatePendingBooking(booking);

                if (!"PENDING".equals(payment.getStatus())) {
                        throw new IllegalStateException(
                                        "Only pending payments can be cancelled");
                }

                payment.markCancelled();

                return toResponse(payment);
        }

        private Booking getOwnedBooking(UUID bookingId, UUID userId) {
                Booking booking = bookingRepository.findByIdForUpdate(bookingId)
                                .orElseThrow(() -> new IllegalArgumentException("Booking not found"));

                if (!booking.getUserId().equals(userId)) {
                        throw new IllegalStateException(
                                        "You are not authorized to access this booking");
                }

                return booking;
        }

        private void validatePendingBooking(Booking booking) {
                if (!"PENDING_PAYMENT".equals(booking.getStatus())) {
                        throw new IllegalStateException(
                                        "Booking is not awaiting payment");
                }

                if (booking.getExpiresAt() == null
                                || !booking.getExpiresAt().isAfter(Instant.now())) {
                        throw new IllegalStateException(
                                        "Booking payment window has expired");
                }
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
                                payment.getCreatedAt());
        }
}
