package com.lamp.dashboard.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardCreateRequest {

    @NotBlank(message = "Dashboard name is required")
    @Size(max = 255, message = "Name must not exceed 255 characters")
    private String name;

    private String description;

    @Size(max = 255, message = "Slug must not exceed 255 characters")
    private String slug;

    private List<Map<String, Object>> layout;
    private List<Map<String, Object>> variables;
    private Map<String, Object> timeRange;
    private Integer refreshInterval;
    private String[] tags;
    private boolean isPublic;
    private UUID folderId;
}
