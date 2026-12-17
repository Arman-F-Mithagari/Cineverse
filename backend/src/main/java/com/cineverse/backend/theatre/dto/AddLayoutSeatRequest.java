package com.cineverse.backend.theatre.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.UUID;

public class AddLayoutSeatRequest {

    @NotNull(message = "Seat ID is required")
    private UUID seatId;

    @NotBlank(message = "Row label is required")
    @Size(max = 10, message = "Row label cannot exceed 10 characters")
    private String rowLabel;

    @NotNull(message = "Seat number is required")
    @Positive(message = "Seat number must be greater than zero")
    private Integer seatNumber;

    @NotNull(message = "X position is required")
    @Digits(integer = 7, fraction = 3)
    private BigDecimal positionX;

    @NotNull(message = "Y position is required")
    @Digits(integer = 7, fraction = 3)
    private BigDecimal positionY;

    @Digits(integer = 5, fraction = 3)
    private BigDecimal rotation = BigDecimal.ZERO;

    @NotBlank(message = "Seat type is required")
    @Size(max = 30)
    private String seatType = "STANDARD";

    public UUID getSeatId() {
        return seatId;
    }

    public void setSeatId(UUID seatId) {
        this.seatId = seatId;
    }

    public String getRowLabel() {
        return rowLabel;
    }

    public void setRowLabel(String rowLabel) {
        this.rowLabel = rowLabel;
    }

    public Integer getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(Integer seatNumber) {
        this.seatNumber = seatNumber;
    }

    public BigDecimal getPositionX() {
        return positionX;
    }

    public void setPositionX(BigDecimal positionX) {
        this.positionX = positionX;
    }

    public BigDecimal getPositionY() {
        return positionY;
    }

    public void setPositionY(BigDecimal positionY) {
        this.positionY = positionY;
    }

    public BigDecimal getRotation() {
        return rotation;
    }

    public void setRotation(BigDecimal rotation) {
        this.rotation = rotation;
    }

    public String getSeatType() {
        return seatType;
    }

    public void setSeatType(String seatType) {
        this.seatType = seatType;
    }
}