
package com.cineverse.backend.theatre.dto;

import com.cineverse.backend.theatre.entity.LayoutSeat;
import com.cineverse.backend.theatre.entity.SeatCategory;

import java.math.BigDecimal;
import java.util.UUID;

public class LayoutSeatResponse {

    private UUID layoutId;
    private UUID screenId;
    private UUID seatId;
    private String rowLabel;
    private Integer seatNumber;
    private BigDecimal positionX;
    private BigDecimal positionY;
    private BigDecimal rotation;
    private String seatType;
    private SeatCategory category;

    public LayoutSeatResponse(LayoutSeat layoutSeat) {
        this(layoutSeat, null);
    }

    public LayoutSeatResponse(LayoutSeat layoutSeat, SeatCategory category) {
        this.layoutId = layoutSeat.getLayoutId();
        this.screenId = layoutSeat.getScreenId();
        this.seatId = layoutSeat.getSeatId();
        this.rowLabel = layoutSeat.getRowLabel();
        this.seatNumber = layoutSeat.getSeatNumber();
        this.positionX = layoutSeat.getPositionX();
        this.positionY = layoutSeat.getPositionY();
        this.rotation = layoutSeat.getRotation();
        this.seatType = layoutSeat.getSeatType();
        this.category = category;
    }

    public UUID getLayoutId() { return layoutId; }
    public UUID getScreenId() { return screenId; }
    public UUID getSeatId() { return seatId; }
    public String getRowLabel() { return rowLabel; }
    public Integer getSeatNumber() { return seatNumber; }
    public BigDecimal getPositionX() { return positionX; }
    public BigDecimal getPositionY() { return positionY; }
    public BigDecimal getRotation() { return rotation; }
    public String getSeatType() { return seatType; }
    public SeatCategory getCategory() { return category; }
}
