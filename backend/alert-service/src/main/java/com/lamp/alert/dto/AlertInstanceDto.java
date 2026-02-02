package com.lamp.alert.dto;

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
public class AlertInstanceDto {

    private UUID id;
    private UUID ruleId;
    private String fingerprint;
    private String status;
    private String severity;
    private Instant triggeredAt;
    private Instant resolvedAt;
    private Instant acknowledgedAt;
    private UUID acknowledgedBy;
    private BigDecimal value;
    private Map<String, String> labels;
    private Map<String, String> annotations;
    private Instant createdAt;
    private String ruleName;
}
