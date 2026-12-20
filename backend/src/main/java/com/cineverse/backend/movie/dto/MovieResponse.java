
package com.cineverse.backend.movie.dto;

import com.cineverse.backend.movie.entity.Movie;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public class MovieResponse {

    private final UUID movieId;
    private final String title;
    private final String description;
    private final Integer durationMinutes;
    private final LocalDate releaseDate;
    private final String certification;
    private final String posterUrl;
    private final String backdropUrl;
    private final String status;
    private final Instant createdAt;

    public MovieResponse(Movie movie) {
        this.movieId = movie.getMovieId();
        this.title = movie.getTitle();
        this.description = movie.getDescription();
        this.durationMinutes = movie.getDurationMinutes();
        this.releaseDate = movie.getReleaseDate();
        this.certification = movie.getCertification();
        this.posterUrl = movie.getPosterUrl();
        this.backdropUrl = movie.getBackdropUrl();
        this.status = movie.getStatus();
        this.createdAt = movie.getCreatedAt();
    }

    public UUID getMovieId() {
        return movieId;
    }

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

    public String getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}

