package com.cineverse.backend.theatre.dto;

import com.cineverse.backend.theatre.entity.SeatCategory;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CreateSeatRequest {

    @NotBlank(message = "Seat code is required")
    @Size(max = 20, message = "Seat code cannot exceed 20 characters")
    private String seatCode;

    private SeatCategory category = SeatCategory.STANDARD;

    public String getSeatCode() {
        return seatCode;
    }

    public void setSeatCode(String seatCode) {
        this.seatCode = seatCode;
    }

    public SeatCategory getCategory() {
        return category;
    }

    public void setCategory(SeatCategory category) {
        this.category = category;
    }
}