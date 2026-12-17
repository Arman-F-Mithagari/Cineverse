package com.cineverse.backend.theatre.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CreateSeatRequest {

    @NotBlank(message = "Seat code is required")
    @Size(max = 20, message = "Seat code cannot exceed 20 characters")
    private String seatCode;

    public String getSeatCode() {
        return seatCode;
    }

    public void setSeatCode(String seatCode) {
        this.seatCode = seatCode;
    }
}
