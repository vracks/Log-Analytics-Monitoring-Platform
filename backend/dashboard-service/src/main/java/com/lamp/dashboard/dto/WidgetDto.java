package com.lamp.dashboard.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class WidgetDto {

    private UUID id;
    private UUID dashboardId;
    private String type;
    private String title;
    private String description;
    private Map<String, Object> config;
    private Map<String, Object> position;
    private String dataSource;
    private String query;
    private Instant createdAt;
    private Instant updatedAt;
}
