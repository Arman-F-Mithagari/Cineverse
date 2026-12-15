
package com.cineverse.backend.theatre.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "theatres")
public class Theatre {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "theatre_id")
    private UUID theatreId;

    @Column(name = "chain_id", nullable = false)
    private UUID chainId;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 100)
    private String city;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String address;

    @Column(precision = 10, scale = 7)
    private BigDecimal latitude;

    @Column(precision = 10, scale = 7)
    private BigDecimal longitude;

    @Column(nullable = false, length = 20)
    private String status = "ACTIVE";

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected Theatre() {
        // Required by JPA
    }

    public Theatre(
            UUID chainId,
            String name,
            String city,
            String address,
            BigDecimal latitude,
            BigDecimal longitude) {

        this.chainId = chainId;
        this.name = name;
        this.city = city;
        this.address = address;
        this.latitude = latitude;
        this.longitude = longitude;
        this.status = "ACTIVE";
    }

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }

    public UUID getTheatreId() {
        return theatreId;
    }

    public UUID getChainId() {
        return chainId;
    }

    public String getName() {
        return name;
    }

    public String getCity() {
        return city;
    }

    public String getAddress() {
        return address;
    }

    public BigDecimal getLatitude() {
        return latitude;
    }

    public BigDecimal getLongitude() {
        return longitude;
    }

    public String getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void updateDetails(
            String name,
            String city,
            String address,
            BigDecimal latitude,
            BigDecimal longitude) {

        this.name = name;
        this.city = city;
        this.address = address;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public void updateStatus(String status) {
        this.status = status;
    }

    public void deactivate() {
        this.status = "INACTIVE";
    }
}
