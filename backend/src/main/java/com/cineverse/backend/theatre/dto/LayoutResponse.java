package com.cineverse.backend.theatre.dto;

import com.cineverse.backend.theatre.entity.Layout;

import java.time.Instant;
import java.util.UUID;

public class LayoutResponse {

    private UUID layoutId;
    private UUID screenId;
    private Integer version;
    private String layoutConfig;
    private String modelUrl;
    private Boolean isActive;
    private Instant createdAt;

    public LayoutResponse(Layout layout) {
        this.layoutId = layout.getLayoutId();
        this.screenId = layout.getScreenId();
        this.version = layout.getVersion();
        this.layoutConfig = layout.getLayoutConfig();
        this.modelUrl = layout.getModelUrl();
        this.isActive = layout.getIsActive();
        this.createdAt = layout.getCreatedAt();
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
