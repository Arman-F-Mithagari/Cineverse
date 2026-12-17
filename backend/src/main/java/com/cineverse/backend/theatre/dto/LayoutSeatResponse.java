package com.cineverse.backend.theatre.dto;

import com.cineverse.backend.theatre.entity.LayoutSeat;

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

    public LayoutSeatResponse(LayoutSeat layoutSeat) {
        this.layoutId = layoutSeat.getLayoutId();
        this.screenId = layoutSeat.getScreenId();
        this.seatId = layoutSeat.getSeatId();
        this.rowLabel = layoutSeat.getRowLabel();
        this.seatNumber = layoutSeat.getSeatNumber();
        this.positionX = layoutSeat.getPositionX();
        this.positionY = layoutSeat.getPositionY();
        this.rotation = layoutSeat.getRotation();
        this.seatType = layoutSeat.getSeatType();
    }

    public UUID getLayoutId() {
        return layoutId;
    }

    public UUID getScreenId() {
        return screenId;
    }

    public UUID getSeatId() {
        return seatId;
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