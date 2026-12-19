package com.cineverse.backend.theatre.dto;

import com.cineverse.backend.theatre.entity.Seat;
import com.cineverse.backend.theatre.entity.SeatCategory;

import java.time.Instant;
import java.util.UUID;

public class SeatResponse {

    private UUID seatId;
    private UUID screenId;
    private String seatCode;
    private SeatCategory category;
    private Boolean isActive;
    private Instant createdAt;

    public SeatResponse(Seat seat) {
        this.seatId = seat.getSeatId();
        this.screenId = seat.getScreenId();
        this.seatCode = seat.getSeatCode();
        this.category = seat.getCategory();
        this.isActive = seat.getIsActive();
        this.createdAt = seat.getCreatedAt();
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