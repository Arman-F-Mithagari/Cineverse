package com.cineverse.backend.theatre.entity;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
    name = "seats",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_seat_screen_code",
            columnNames = {"screen_id", "seat_code"}
        ),
        @UniqueConstraint(
            name = "uk_seat_id_screen",
            columnNames = {"seat_id", "screen_id"}
        )
    }
)
public class Seat {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "seat_id")
    private UUID seatId;

    @Column(name = "screen_id", nullable = false)
    private UUID screenId;

    @Column(name = "seat_code", nullable = false, length = 20)
    private String seatCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 20)
    private SeatCategory category = SeatCategory.STANDARD;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Seat() {
    }

    public Seat(UUID screenId, String seatCode) {
        this.screenId = screenId;
        this.seatCode = seatCode;
        this.category = SeatCategory.STANDARD;
        this.isActive = true;
    }

    public void updateCategory(SeatCategory category) {
        this.category = category;
    }

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }

    public void deactivate() {
        this.isActive = false;
    }

    public void activate() {
        this.isActive = true;
    }

    public UUID getSeatId() {
        return seatId;
    }

    public UUID getScreenId() {
        return screenId;
    }

    public String getSeatCode() {
        return seatCode;
    }

    public SeatCategory getCategory() {
        return category;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}