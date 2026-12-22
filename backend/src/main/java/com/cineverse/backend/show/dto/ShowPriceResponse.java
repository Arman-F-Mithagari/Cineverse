
package com.cineverse.backend.show.dto;

import com.cineverse.backend.show.entity.ShowPrice;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public class ShowPriceResponse {

    private UUID showPriceId;
    private UUID showId;
    private String seatCategory;
    private BigDecimal price;
    private String currency;
    private Instant createdAt;

    public ShowPriceResponse(ShowPrice showPrice) {
        this.showPriceId = showPrice.getShowPriceId();
        this.showId = showPrice.getShowId();
        this.seatCategory = showPrice.getSeatCategory();
        this.price = showPrice.getPrice();
        this.currency = showPrice.getCurrency();
        this.createdAt = showPrice.getCreatedAt();
    }

    public UUID getShowPriceId() {
        return showPriceId;
    }

    public UUID getShowId() {
        return showId;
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
}

