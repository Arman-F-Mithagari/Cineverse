
package com.cineverse.backend.theatre.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(
    name = "theatre_default_prices",
    uniqueConstraints = {
        @UniqueConstraint(
            name = "theatre_default_prices_theatre_category_key",
            columnNames = {"theatre_id", "seat_category"}
        )
    }
)
public class TheatreDefaultPrice {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "theatre_default_price_id")
    private UUID theatreDefaultPriceId;

    @Column(name = "theatre_id", nullable = false)
    private UUID theatreId;

    @Column(name = "seat_category", nullable = false, length = 30)
    private String seatCategory;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @Column(nullable = false, length = 3)
    private String currency = "INR";

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    protected TheatreDefaultPrice() {
        // Required by JPA
    }

    public TheatreDefaultPrice(
            UUID theatreId,
            String seatCategory,
            BigDecimal price,
            String currency) {

        this.theatreId = theatreId;
        this.seatCategory = seatCategory;
        this.price = price;
        this.currency = currency != null ? currency : "INR";
    }

    @PrePersist
    protected void onCreate() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = Instant.now();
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

    public void updatePrice(BigDecimal price) {
        this.price = price;
    }

    public void updateCurrency(String currency) {
        this.currency = currency;
    }
}
