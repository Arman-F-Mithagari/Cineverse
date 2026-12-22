
package com.cineverse.backend.theatre.dto;

import com.cineverse.backend.theatre.entity.TheatreDefaultPrice;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public class TheatreDefaultPriceResponse {

    private UUID theatreDefaultPriceId;
    private UUID theatreId;
    private String seatCategory;
    private BigDecimal price;
    private String currency;
    private Instant createdAt;
    private Instant updatedAt;

    public TheatreDefaultPriceResponse(TheatreDefaultPrice price) {
        this.theatreDefaultPriceId = price.getTheatreDefaultPriceId();
        this.theatreId = price.getTheatreId();
        this.seatCategory = price.getSeatCategory();
        this.price = price.getPrice();
        this.currency = price.getCurrency();
        this.createdAt = price.getCreatedAt();
        this.updatedAt = price.getUpdatedAt();
    }

    public UUID getTheatreDefaultPriceId() {
        return theatreDefaultPriceId;
    }

    public UUID getTheatreId() {
        return theatreId;
    }

    public String getSeatCategory() {
        return seatCategory;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public String getCurrency() {
        return currency;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}
