package com.cineverse.backend.theatre.dto;

import jakarta.validation.constraints.NotBlank;

public class CreateLayoutRequest {

    @NotBlank(message = "Layout configuration is required")
    private String layoutConfig;

    private String modelUrl;

    public String getLayoutConfig() {
        return layoutConfig;
    }

    public void setLayoutConfig(String layoutConfig) {
        this.layoutConfig = layoutConfig;
    }

    public String getModelUrl() {
        return modelUrl;
    }

    public void setModelUrl(String modelUrl) {
        this.modelUrl = modelUrl;
    }
}
