package com.lamp.dashboard.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WidgetCreateRequest {

    @NotNull(message = "Dashboard ID is required")
    private UUID dashboardId;

    @NotBlank(message = "Widget type is required")
    @Size(max = 50, message = "Type must not exceed 50 characters")
    private String type;

    @Size(max = 255, message = "Title must not exceed 255 characters")
    private String title;

    private String description;

    @NotNull(message = "Config is required")
    private Map<String, Object> config;

    @NotNull(message = "Position is required")
    private Map<String, Object> position;

    @NotBlank(message = "Data source is required")
    private String dataSource;

    private String query;
}
