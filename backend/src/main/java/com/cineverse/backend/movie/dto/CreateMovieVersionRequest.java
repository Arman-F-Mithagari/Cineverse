
package com.cineverse.backend.movie.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.util.UUID;

public class CreateMovieVersionRequest {

    @NotBlank(message = "Language is required")
    @Size(max = 50, message = "Language cannot exceed 50 characters")
    private String language;

    @Size(max = 30, message = "Format cannot exceed 30 characters")
    private String format = "2D";

    @Size(max = 50, message = "Subtitle language cannot exceed 50 characters")
    private String subtitleLanguage;

    public String getLanguage() {
        return language;
    }

    public String getFormat() {
        return format;
    }

    public String getSubtitleLanguage() {
        return subtitleLanguage;
    }
}

