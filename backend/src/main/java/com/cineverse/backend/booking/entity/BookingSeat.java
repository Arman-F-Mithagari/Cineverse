
package com.cineverse.backend.booking.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
    name = "booking_seats",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "unique_booking_seat",
            columnNames = {"booking_id", "seat_id"}
        )
    }
)
public class BookingSeat {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "booking_seat_id", updatable = false, nullable = false)
    private UUID bookingSeatId;

    @Column(name = "booking_id", nullable = false)
    private UUID bookingId;

    @Column(name = "show_id", nullable = false)
    private UUID showId;

    @Column(name = "seat_id", nullable = false)
    private UUID seatId;

    @Column(name = "seat_label", nullable = false, length = 30)
    private String seatLabel;

    @Column(name = "price", nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected BookingSeat() {
    }

    public BookingSeat(
            UUID bookingId,
            UUID showId,
            UUID seatId,
            String seatLabel,
            BigDecimal price) {

        this.bookingId = bookingId;
        this.showId = showId;
        this.seatId = seatId;
        this.seatLabel = seatLabel;
        this.price = price;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
    }

    public UUID getBookingSeatId() {
        return bookingSeatId;
    }

    public UUID getBookingId() {
        return bookingId;
    }

    public UUID getShowId() {
        return showId;
    }

    public UUID getSeatId() {
        return seatId;
    }

    public String getSeatLabel() {
        return seatLabel;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}

