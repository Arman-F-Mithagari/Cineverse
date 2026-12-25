
package com.cineverse.backend.payment.entity;

import jakarta.persistence.*;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "payments", uniqueConstraints = {
        @UniqueConstraint(name = "uq_payments_gateway_reference", columnNames = { "gateway", "gateway_reference" })
})
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "payment_id", updatable = false, nullable = false)
    private UUID paymentId;

    @Column(name = "booking_id", nullable = false)
    private UUID bookingId;

    @Column(name = "gateway", nullable = false, length = 50)
    private String gateway;

    @Column(name = "gateway_reference", length = 150)
    private String gatewayReference;

    @Column(name = "amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @JdbcTypeCode(SqlTypes.CHAR)
    @Column(name = "currency", nullable = false, length = 3)
    private String currency = "INR";

    @Column(name = "payment_method", length = 50)
    private String paymentMethod;

    @Column(name = "status", nullable = false, length = 20)
    private String status = "PENDING";

    @Column(name = "idempotency_key", nullable = false, unique = true, length = 150)
    private String idempotencyKey;

    @Column(name = "paid_at")
    private Instant paidAt;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Payment() {
        // Required by JPA
    }

    public Payment(
            UUID bookingId,
            String gateway,
            BigDecimal amount,
            String currency,
            String idempotencyKey) {

        this.bookingId = bookingId;
        this.gateway = gateway;
        this.amount = amount;
        this.currency = currency;
        this.idempotencyKey = idempotencyKey;
        this.status = "PENDING";
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
    }

    public UUID getPaymentId() {
        return paymentId;
    }

    public UUID getBookingId() {
        return bookingId;
    }

    public String getGateway() {
        return gateway;
    }

    public String getGatewayReference() {
        return gatewayReference;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    public String getPaymentMethod() {
        return paymentMethod;
    }

    public String getStatus() {
        return status;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public Instant getPaidAt() {
        return paidAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setGatewayReference(String gatewayReference) {
        this.gatewayReference = gatewayReference;
    }

    public void markSuccessful(String paymentMethod) {

        if (!"PENDING".equals(this.status)) {
            throw new IllegalStateException(
                    "Only pending payments can be marked successful");
        }

        this.status = "SUCCESS";
        this.paymentMethod = paymentMethod;
        this.paidAt = Instant.now();
    }

    public void markFailed() {

        if (!"PENDING".equals(this.status)) {
            throw new IllegalStateException(
                    "Only pending payments can be marked failed");
        }

        this.status = "FAILED";
    }

    public void markCancelled() {

        if (!"PENDING".equals(this.status)) {
            throw new IllegalStateException(
                    "Only pending payments can be cancelled");
        }

        this.status = "CANCELLED";
    }
}
