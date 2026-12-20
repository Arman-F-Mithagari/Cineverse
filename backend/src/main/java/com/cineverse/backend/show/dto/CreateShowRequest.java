
package com.cineverse.backend.show.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.AssertTrue;

import java.time.Instant;
import java.util.UUID;

public class CreateShowRequest {

    @NotNull(message = "Movie version ID is required")
    private UUID movieVersionId;

    @NotNull(message = "Screen ID is required")
    private UUID screenId;

    @NotNull(message = "Layout ID is required")
    private UUID layoutId;

    @NotNull(message = "Show start time is required")
    @Future(message = "Show start time must be in the future")
    private Instant startAt;

    @NotNull(message = "Show end time is required")
    @Future(message = "Show end time must be in the future")
    private Instant endAt;

    public UUID getMovieVersionId() {
        return movieVersionId;
    }

    public void setMovieVersionId(UUID movieVersionId) {
        this.movieVersionId = movieVersionId;
    }

    public UUID getScreenId() {
        return screenId;
    }

    public void setScreenId(UUID screenId) {
        this.screenId = screenId;
    }

    public UUID getLayoutId() {
        return layoutId;
    }

    public void setLayoutId(UUID layoutId) {
        this.layoutId = layoutId;
    }

    public Instant getStartAt() {
        return startAt;
    }

    public void setStartAt(Instant startAt) {
        this.startAt = startAt;
    }

    public Instant getEndAt() {
        return endAt;
    }

    public void setEndAt(Instant endAt) {
        this.endAt = endAt;
    }

    @AssertTrue(message = "Show end time must be after start time")
    public boolean isEndTimeValid() {
        if (startAt == null || endAt == null) {
            return true;
        }

        return endAt.isAfter(startAt);
    }
}

