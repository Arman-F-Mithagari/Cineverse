
package com.cineverse.backend.movie.entity;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
    name = "movie_versions",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "movie_versions_movie_id_language_format_subtitle_language_key",
            columnNames = {
                "movie_id",
                "language",
                "format",
                "subtitle_language"
            }
        ),
        @UniqueConstraint(
            name = "movie_versions_movie_version_id_movie_id_key",
            columnNames = {
                "movie_version_id",
                "movie_id"
            }
        )
    }
)
public class MovieVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "movie_version_id")
    private UUID movieVersionId;

    @Column(name = "movie_id", nullable = false)
    private UUID movieId;

    @Column(nullable = false, length = 50)
    private String language;

    @Column(nullable = false, length = 30)
    private String format = "2D";

    @Column(name = "subtitle_language", length = 50)
    private String subtitleLanguage;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected MovieVersion() {
        // Required by JPA
    }

    public MovieVersion(
            UUID movieId,
            String language,
            String format,
            String subtitleLanguage) {

        this.movieId = movieId;
        this.language = language;
        this.format = format != null ? format : "2D";
        this.subtitleLanguage = subtitleLanguage;
    }

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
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

