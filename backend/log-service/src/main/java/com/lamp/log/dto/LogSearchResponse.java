package com.lamp.log.dto;

import com.lamp.log.model.LogEntry;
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
public class LogSearchResponse {

    private List<LogEntry> logs;

    private long total;

    private int page;

    private int size;

    private int totalPages;

    private Map<String, Long> levelCounts;

    private Map<String, Long> serviceCounts;

    private List<HistogramBucket> histogram;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class HistogramBucket {
        private long timestamp;
        private long count;
    }
}
