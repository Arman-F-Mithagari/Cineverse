
package com.cineverse.backend.booking.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "bookings")
public class Booking {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "booking_id", updatable = false, nullable = false)
    private UUID bookingId;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    @Column(name = "show_id", nullable = false)
    private UUID showId;

    @Column(name = "booking_reference", nullable = false, unique = true, length = 30)
    private String bookingReference;

    @Column(name = "hold_token", nullable = false, unique = true)
    private UUID holdToken;

    @Column(name = "status", nullable = false, length = 25)
    private String status = "PENDING_PAYMENT";

    @Column(name = "subtotal", nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;

    @Column(name = "convenience_fee", nullable = false, precision = 10, scale = 2)
    private BigDecimal convenienceFee = BigDecimal.ZERO;

    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "currency", nullable = false, length = 3)
    private String currency = "INR";

    @Column(name = "expires_at")
    private Instant expiresAt;

    @Column(name = "confirmed_at")
    private Instant confirmedAt;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Booking() {
        // Required by JPA
    }

    public Booking(
            UUID userId,
            UUID showId,
            String bookingReference,
            UUID holdToken,
            BigDecimal subtotal,
            BigDecimal convenienceFee,
            BigDecimal totalAmount,
            Instant expiresAt) {

        this.userId = userId;
        this.showId = showId;
        this.bookingReference = bookingReference;
        this.holdToken = holdToken;
        this.subtotal = subtotal;
        this.convenienceFee = convenienceFee;
        this.totalAmount = totalAmount;
        this.currency = "INR";
        this.status = "PENDING_PAYMENT";
        this.expiresAt = expiresAt;
    }

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public UUID getBookingId() {
        return bookingId;
    }

    public UUID getUserId() {
        return userId;
    }

    public UUID getShowId() {
        return showId;
    }

    public String getBookingReference() {
        return bookingReference;
    }

    public UUID getHoldToken() {
        return holdToken;
    }

    public String getStatus() {
        return status;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public BigDecimal getConvenienceFee() {
        return convenienceFee;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public String getCurrency() {
        return currency;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public Instant getConfirmedAt() {
        return confirmedAt;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void confirm() {

        if (!"PENDING_PAYMENT".equals(this.status)) {
            throw new IllegalStateException(
                    "Only pending bookings can be confirmed");
        }

        this.status = "CONFIRMED";
        this.confirmedAt = Instant.now();
        this.holdToken = null;
        this.expiresAt = null;
    }

    public void expire() {

        if (!"PENDING_PAYMENT".equals(this.status)) {
            throw new IllegalStateException(
                    "Only pending bookings can expire");
        }

        this.status = "EXPIRED";
        this.holdToken = null;
        this.expiresAt = null;
    }

    public void cancel() {

        if (!"PENDING_PAYMENT".equals(this.status)) {
            throw new IllegalStateException(
                    "Only pending bookings can be cancelled");
        }

        this.status = "CANCELLED";
        this.holdToken = null;
        this.expiresAt = null;
    }
}
