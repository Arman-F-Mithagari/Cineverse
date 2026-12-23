
package com.cineverse.backend.show.entity;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

public class ShowSeatId implements Serializable {

    private UUID showId;
    private UUID seatId;

    public ShowSeatId() {
    }

    public ShowSeatId(UUID showId, UUID seatId) {
        this.showId = showId;
        this.seatId = seatId;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) return true;

        if (!(object instanceof ShowSeatId)) return false;

        ShowSeatId that = (ShowSeatId) object;

        return Objects.equals(showId, that.showId)
                && Objects.equals(seatId, that.seatId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(showId, seatId);
    }
}
