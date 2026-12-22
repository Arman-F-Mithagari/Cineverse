
package com.cineverse.backend.show.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
    name = "show_prices",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "show_prices_show_id_seat_category_key",
            columnNames = {"show_id", "seat_category"}
        )
    }
)
public class ShowPrice {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "show_price_id")
    private UUID showPriceId;

    @Column(name = "show_id", nullable = false)
    private UUID showId;

    @Column(name = "seat_category", nullable = false)
    private String seatCategory;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(nullable = false, length = 3)
    private String currency = "INR";

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected ShowPrice() {
        // Required by JPA
    }

    public ShowPrice(
            UUID showId,
            String seatCategory,
            BigDecimal price,
            String currency) {

        this.showId = showId;
        this.seatCategory = seatCategory;
        this.price = price;
        this.currency = currency != null ? currency : "INR";
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = Instant.now();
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

    public void updatePrice(BigDecimal price) {
        this.price = price;
    }

    public void updateCurrency(String currency) {
        this.currency = currency;
    }
}
