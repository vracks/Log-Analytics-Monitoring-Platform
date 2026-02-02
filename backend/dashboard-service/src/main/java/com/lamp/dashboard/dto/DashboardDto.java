package com.lamp.dashboard.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class DashboardDto {

    private UUID id;
    private String name;
    private String description;
    private String slug;
    private List<Map<String, Object>> layout;
    private List<Map<String, Object>> variables;
    private Map<String, Object> timeRange;
    private Integer refreshInterval;
    private String[] tags;
    private boolean isPublic;
    private boolean isStarred;
    private Integer version;
    private UUID folderId;
    private UUID createdBy;
    private Instant createdAt;
    private Instant updatedAt;
    private List<WidgetDto> widgets;
    private Integer widgetCount;
}
