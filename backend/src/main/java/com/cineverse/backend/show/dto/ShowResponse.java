
package com.cineverse.backend.show.dto;

import com.cineverse.backend.show.entity.Show;

import java.time.Instant;
import java.util.UUID;

public class ShowResponse {

    private UUID showId;
    private UUID movieVersionId;
    private UUID screenId;
    private UUID layoutId;
    private Instant startAt;
    private Instant endAt;
    private String status;
    private Instant createdAt;
    private Instant updatedAt;

    public ShowResponse(Show show) {
        this.showId = show.getShowId();
        this.movieVersionId = show.getMovieVersionId();
        this.screenId = show.getScreenId();
        this.layoutId = show.getLayoutId();
        this.startAt = show.getStartAt();
        this.endAt = show.getEndAt();
        this.status = show.getStatus();
        this.createdAt = show.getCreatedAt();
        this.updatedAt = show.getUpdatedAt();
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
}
