package com.cineverse.backend.theatre.dto;

import com.cineverse.backend.theatre.entity.SeatCategory;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public class BulkCreateSeatsRequest {

    @NotEmpty(message = "Row labels are required")
    @Size(max = 26, message = "Maximum 26 rows are allowed")
    private List<
            @NotNull(message = "Row label cannot be null")
            @Size(min = 1, max = 10, message = "Row label must contain 1 to 10 characters")
            String
    > rowLabels;

    @NotNull(message = "Seats per row is required")
    @Min(value = 1, message = "At least one seat per row is required")
    @Max(value = 50, message = "Maximum 50 seats per row are allowed")
    private Integer seatsPerRow;

    private SeatCategory category = SeatCategory.STANDARD;

    public List<String> getRowLabels() {
        return rowLabels;
    }

    public void setRowLabels(List<String> rowLabels) {
        this.rowLabels = rowLabels;
    }

    public Integer getSeatsPerRow() {
        return seatsPerRow;
    }

    public void setSeatsPerRow(Integer seatsPerRow) {
        this.seatsPerRow = seatsPerRow;
    }

    public SeatCategory getCategory() {
        return category;
    }

    public void setCategory(SeatCategory category) {
        this.category = category;
    }
}