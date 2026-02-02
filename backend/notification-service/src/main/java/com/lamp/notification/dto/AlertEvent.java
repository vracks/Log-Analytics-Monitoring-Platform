package com.lamp.notification.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlertEvent {

    private UUID alertInstanceId;
    private UUID ruleId;
    private String ruleName;
    private String status;
    private String severity;
    private BigDecimal value;
    private Map<String, String> labels;
    private Map<String, String> annotations;
    private UUID[] notificationChannels;
    private Instant triggeredAt;
    private Instant resolvedAt;
}
