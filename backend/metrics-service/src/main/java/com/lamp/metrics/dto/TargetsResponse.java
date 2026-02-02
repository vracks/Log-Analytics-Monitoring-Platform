package com.lamp.metrics.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class TargetsResponse {

    private String status;
    private TargetsData data;
    private String error;
    private String errorType;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TargetsData {
        private List<ActiveTarget> activeTargets;
        private List<DroppedTarget> droppedTargets;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ActiveTarget {
        private Map<String, String> discoveredLabels;
        private Map<String, String> labels;
        private String scrapePool;
        private String scrapeUrl;
        private String globalUrl;
        private String lastError;
        private String lastScrape;
        private double lastScrapeDuration;
        private String health;
        private long scrapeInterval;
        private long scrapeTimeout;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DroppedTarget {
        private Map<String, String> discoveredLabels;
    }
}
