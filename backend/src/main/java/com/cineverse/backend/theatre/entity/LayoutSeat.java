package com.cineverse.backend.theatre.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(
    name = "layout_seats",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "uk_layout_seat_row_number",
            columnNames = {"layout_id", "row_label", "seat_number"}
        )
    }
)
@IdClass(LayoutSeatId.class)
public class LayoutSeat {

    @Id
    @Column(name = "layout_id", nullable = false)
    private UUID layoutId;

    @Id
    @Column(name = "seat_id", nullable = false)
    private UUID seatId;

    @Column(name = "screen_id", nullable = false)
    private UUID screenId;

    @Column(name = "row_label", nullable = false, length = 10)
    private String rowLabel;

    @Column(name = "seat_number", nullable = false)
    private Integer seatNumber;

    @Column(name = "position_x", nullable = false, precision = 10, scale = 3)
    private BigDecimal positionX;

    @Column(name = "position_y", nullable = false, precision = 10, scale = 3)
    private BigDecimal positionY;

    @Column(name = "rotation", nullable = false, precision = 8, scale = 3)
    private BigDecimal rotation = BigDecimal.ZERO;

    @Column(name = "seat_type", nullable = false, length = 30)
    private String seatType = "STANDARD";

    protected LayoutSeat() {
    }

    public LayoutSeat(
            UUID layoutId,
            UUID screenId,
            UUID seatId,
            String rowLabel,
            Integer seatNumber,
            BigDecimal positionX,
            BigDecimal positionY,
            BigDecimal rotation,
            String seatType
    ) {
        this.layoutId = layoutId;
        this.screenId = screenId;
        this.seatId = seatId;
        this.rowLabel = rowLabel;
        this.seatNumber = seatNumber;
        this.positionX = positionX;
        this.positionY = positionY;
        this.rotation = rotation != null ? rotation : BigDecimal.ZERO;
        this.seatType = seatType != null ? seatType : "STANDARD";
    }

    public UUID getLayoutId() {
        return layoutId;
    }

    public UUID getSeatId() {
        return seatId;
    }

    public UUID getScreenId() {
        return screenId;
    }

    public String getRowLabel() {
        return rowLabel;
    }

    public Integer getSeatNumber() {
        return seatNumber;
    }

    public BigDecimal getPositionX() {
        return positionX;
    }

    public BigDecimal getPositionY() {
        return positionY;
    }

    public BigDecimal getRotation() {
        return rotation;
    }

    public String getSeatType() {
        return seatType;
    }
}
