package com.lamp.log.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class SavedSearchDto {

    private UUID id;

    @NotBlank(message = "Name is required")
    private String name;

    private String description;

    @NotBlank(message = "Source is required")
    private String source;

    @NotNull(message = "Query is required")
    private Map<String, Object> query;

    private Map<String, Object> filters;

    private Object columns;

    private Map<String, Object> timeRange;

    private boolean isPublic;

    private boolean isPinned;

    private int useCount;

    private UUID createdBy;

    private Instant createdAt;

    private Instant updatedAt;
}
