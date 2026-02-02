package com.lamp.alert.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlertStatsDto {

    private long firingCount;
    private long resolvedCount;
    private long silencedCount;
    private long acknowledgedCount;
    private long totalRules;
    private long enabledRules;
}
