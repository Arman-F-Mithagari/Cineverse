
package com.cineverse.backend.theatre.entity;

import jakarta.persistence.*;

import java.time.Instant;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "layouts", uniqueConstraints = {
        @UniqueConstraint(name = "uk_layout_screen_version", columnNames = { "screen_id", "version" }),
        @UniqueConstraint(name = "uk_layout_id_screen", columnNames = { "layout_id", "screen_id" })
})
public class Layout {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "layout_id")
    private UUID layoutId;

    @Column(name = "screen_id", nullable = false)
    private UUID screenId;

    @Column(nullable = false)
    private Integer version;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "layout_config", nullable = false, columnDefinition = "jsonb")
    private String layoutConfig = "{}";

    @Column(name = "model_url")
    private String modelUrl;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = false;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    protected Layout() {
    }

    public Layout(UUID screenId, Integer version, String layoutConfig, String modelUrl) {
        this.screenId = screenId;
        this.version = version;
        this.layoutConfig = layoutConfig != null ? layoutConfig : "{}";
        this.modelUrl = modelUrl;
        this.isActive = false;
    }

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }

    public void activate() {
        this.isActive = true;
    }

    public void deactivate() {
        this.isActive = false;
    }

    public UUID getLayoutId() {
        return layoutId;
    }

    public UUID getScreenId() {
        return screenId;
    }

    public Integer getVersion() {
        return version;
    }

    public String getLayoutConfig() {
        return layoutConfig;
    }

    public String getModelUrl() {
        return modelUrl;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
