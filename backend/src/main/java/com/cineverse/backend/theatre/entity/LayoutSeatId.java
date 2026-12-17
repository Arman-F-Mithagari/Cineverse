package com.cineverse.backend.theatre.entity;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

public class LayoutSeatId implements Serializable {

    private UUID layoutId;
    private UUID seatId;

    public LayoutSeatId() {
    }

    public LayoutSeatId(UUID layoutId, UUID seatId) {
        this.layoutId = layoutId;
        this.seatId = seatId;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof LayoutSeatId)) {
            return false;
        }

        LayoutSeatId that = (LayoutSeatId) object;

        return Objects.equals(layoutId, that.layoutId)
                && Objects.equals(seatId, that.seatId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(layoutId, seatId);
    }
}