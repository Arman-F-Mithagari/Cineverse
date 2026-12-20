
package com.cineverse.backend.movie.dto;

import jakarta.validation.constraints.*;

import java.time.LocalDate;

public class CreateMovieRequest {

    @NotBlank(message = "Movie title is required")
    @Size(max = 255, message = "Movie title cannot exceed 255 characters")
    private String title;

    private String description;

    @NotNull(message = "Duration is required")
    @Min(value = 1, message = "Duration must be at least 1 minute")
    private Integer durationMinutes;

    private LocalDate releaseDate;

    private String certification;

    private String posterUrl;

    private String backdropUrl;

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public LocalDate getReleaseDate() {
        return releaseDate;
    }

    public String getCertification() {
        return certification;
    }

    public String getPosterUrl() {
        return posterUrl;
    }

    public String getBackdropUrl() {
        return backdropUrl;
    }
}
