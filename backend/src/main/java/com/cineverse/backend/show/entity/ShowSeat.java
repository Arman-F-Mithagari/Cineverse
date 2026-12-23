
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
