package com.lamp.alert.dto;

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
public class AlertRuleDto {

    private UUID id;
    private String name;
    private String description;
    private String type;
    private String source;
    private String query;
    private Map<String, Object> condition;
    private String severity;
    private UUID[] notificationChannels;
    private Map<String, String> labels;
    private Map<String, String> annotations;
    private boolean enabled;
    private int cooldownMinutes;
    private int evaluationIntervalSeconds;
    private int forDurationSeconds;
    private UUID createdBy;
    private Instant createdAt;
    private Instant updatedAt;
    private long firingCount;
}
