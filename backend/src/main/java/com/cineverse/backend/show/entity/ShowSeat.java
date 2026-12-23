
package com.cineverse.backend.show.entity;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "show_seats")
@IdClass(ShowSeatId.class)
public class ShowSeat {

    @Id
    @Column(name = "show_id", nullable = false)
    private UUID showId;

    @Id
    @Column(name = "seat_id", nullable = false)
    private UUID seatId;

    @Column(name = "screen_id", nullable = false)
    private UUID screenId;

    @Column(name = "layout_id", nullable = false)
    private UUID layoutId;

    @Column(name = "status", nullable = false, length = 20)
    private String status = "AVAILABLE";

    @Column(name = "hold_token")
    private UUID holdToken;

    @Column(name = "hold_expires_at")
    private Instant holdExpiresAt;

    @Column(name = "booking_id")
    private UUID bookingId;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    protected ShowSeat() {
    }

    public ShowSeat(
            UUID showId,
            UUID seatId,
            UUID screenId,
            UUID layoutId) {

        this.showId = showId;
        this.seatId = seatId;
        this.screenId = screenId;
        this.layoutId = layoutId;
        this.status = "AVAILABLE";
        this.updatedAt = Instant.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    // Place a temporary hold on the seat
    public void hold(UUID holdToken, Instant holdExpiresAt) {

        if (!"AVAILABLE".equals(this.status)) {
            throw new IllegalStateException(
                    "Seat is not available for holding"
            );
        }

        this.status = "HELD";
        this.holdToken = holdToken;
        this.holdExpiresAt = holdExpiresAt;
        this.bookingId = null;
    }

    // Release a held seat
    public void releaseHold() {

        if (!"HELD".equals(this.status)) {
            throw new IllegalStateException(
                    "Seat is not currently held"
            );
        }

        this.status = "AVAILABLE";
        this.holdToken = null;
        this.holdExpiresAt = null;
        this.bookingId = null;
    }

    // Confirm a held seat after successful payment
    public void book(UUID bookingId) {

        if (!"HELD".equals(this.status)) {
            throw new IllegalStateException(
                    "Only held seats can be booked"
            );
        }

        this.status = "BOOKED";
        this.holdToken = null;
        this.holdExpiresAt = null;
        this.bookingId = bookingId;
    }

    public UUID getShowId() {
        return showId;
    }

    public UUID getSeatId() {
        return seatId;
    }

    public UUID getScreenId() {
        return screenId;
    }

    public UUID getLayoutId() {
        return layoutId;
    }

    public String getStatus() {
        return status;
    }

    public UUID getHoldToken() {
        return holdToken;
    }

    public Instant getHoldExpiresAt() {
        return holdExpiresAt;
    }

    public UUID getBookingId() {
        return bookingId;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
