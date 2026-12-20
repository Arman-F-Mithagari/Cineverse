
package com.cineverse.backend.movie.dto;

import com.cineverse.backend.movie.entity.MovieVersion;

import java.time.Instant;
import java.util.UUID;

public class MovieVersionResponse {

    private final UUID movieVersionId;
    private final UUID movieId;
    private final String language;
    private final String format;
    private final String subtitleLanguage;
    private final Instant createdAt;

    public MovieVersionResponse(MovieVersion movieVersion) {
        this.movieVersionId = movieVersion.getMovieVersionId();
        this.movieId = movieVersion.getMovieId();
        this.language = movieVersion.getLanguage();
        this.format = movieVersion.getFormat();
        this.subtitleLanguage = movieVersion.getSubtitleLanguage();
        this.createdAt = movieVersion.getCreatedAt();
    }

    public UUID getMovieVersionId() {
        return movieVersionId;
    }

    public UUID getMovieId() {
        return movieId;
    }

    public String getLanguage() {
        return language;
    }

    public String getFormat() {
        return format;
    }

    public String getSubtitleLanguage() {
        return subtitleLanguage;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}

