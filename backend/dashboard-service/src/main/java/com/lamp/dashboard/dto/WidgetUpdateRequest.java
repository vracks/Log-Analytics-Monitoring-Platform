package com.lamp.dashboard.dto;

import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class WidgetUpdateRequest {

    @Size(max = 50, message = "Type must not exceed 50 characters")
    private String type;

    @Size(max = 255, message = "Title must not exceed 255 characters")
    private String title;

    private String description;

    private Map<String, Object> config;

    private Map<String, Object> position;

    private String dataSource;

    private String query;
}
