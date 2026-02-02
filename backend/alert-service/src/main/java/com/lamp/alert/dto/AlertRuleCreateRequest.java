package com.lamp.alert.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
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
public class AlertRuleCreateRequest {

    @NotBlank(message = "Name is required")
    private String name;

    private String description;

    @NotBlank(message = "Type is required")
    private String type;

    @NotBlank(message = "Source is required")
    private String source;

    @NotBlank(message = "Query is required")
    private String query;

    @NotNull(message = "Condition is required")
    private Map<String, Object> condition;

    @NotBlank(message = "Severity is required")
    private String severity;

    private UUID[] notificationChannels;
    private Map<String, String> labels;
    private Map<String, String> annotations;
    private Boolean enabled;
    private Integer cooldownMinutes;
    private Integer evaluationIntervalSeconds;
    private Integer forDurationSeconds;
}
