
package com.cineverse.backend.theatre.entity;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "screens", uniqueConstraints = {
        @UniqueConstraint(name = "uk_screen_theatre_name", columnNames = { "theatre_id", "name" })
})
public class Screen {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "screen_id")
    private UUID screenId;

    @Column(name = "theatre_id", nullable = false)
    private UUID theatreId;

    @Column(name = "chain_id", nullable = false)
    private UUID chainId;

    @Column(nullable = false, length = 50)
    private String name;

    @Column(name = "screen_type", length = 50)
    private String screenType;

    @Column(nullable = false, length = 20)
    private String status = "ACTIVE";

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected Screen() {
        // Required by JPA
    }

    public Screen(
            UUID theatreId,
            UUID chainId,
            String name,
            String screenType) {

        this.theatreId = theatreId;
        this.chainId = chainId;
        this.name = name;
        this.screenType = screenType;
        this.status = "ACTIVE";
    }

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }

    public UUID getScreenId() {
        return screenId;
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

    public String getScreenType() {
        return screenType;
    }

    public String getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void updateDetails(String name, String screenType) {
        this.name = name;
        this.screenType = screenType;
    }

    public void updateStatus(String status) {
        this.status = status;
    }
}
