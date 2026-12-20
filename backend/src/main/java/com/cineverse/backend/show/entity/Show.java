
package com.cineverse.backend.show.entity;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "shows")
public class Show {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "show_id")
    private UUID showId;

    @Column(name = "movie_version_id", nullable = false)
    private UUID movieVersionId;

    @Column(name = "screen_id", nullable = false)
    private UUID screenId;

    @Column(name = "layout_id", nullable = false)
    private UUID layoutId;

    @Column(name = "start_at", nullable = false)
    private Instant startAt;

    @Column(name = "end_at", nullable = false)
    private Instant endAt;

    @Column(nullable = false, length = 20)
    private String status = "SCHEDULED";

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected Show() {
        // Required by JPA
    }

    public Show(
            UUID movieVersionId,
            UUID screenId,
            UUID layoutId,
            Instant startAt,
            Instant endAt) {

        this.movieVersionId = movieVersionId;
        this.screenId = screenId;
        this.layoutId = layoutId;
        this.startAt = startAt;
        this.endAt = endAt;
        this.status = "SCHEDULED";
    }

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
    }

    public UUID getShowId() {
        return showId;
    }

    public UUID getMovieVersionId() {
        return movieVersionId;
    }

    public UUID getScreenId() {
        return screenId;
    }

    public UUID getLayoutId() {
        return layoutId;
    }

    public Instant getStartAt() {
        return startAt;
    }

    public Instant getEndAt() {
        return endAt;
    }

    public String getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void updateSchedule(Instant startAt, Instant endAt) {
        this.startAt = startAt;
        this.endAt = endAt;
    }

    public void updateStatus(String status) {
        this.status = status;
    }
}
