package com.cineverse.backend.theatre.dto;

import com.cineverse.backend.theatre.entity.SeatCategory;
import jakarta.validation.constraints.NotNull;

public class UpdateSeatCategoryRequest {

    @NotNull(message = "Seat category is required")
    private SeatCategory category;

    public SeatCategory getCategory() {
        return category;
    }

    public void setCategory(SeatCategory category) {
        this.category = category;
    }
}
