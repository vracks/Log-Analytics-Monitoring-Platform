package com.lamp.log.dto;

import com.lamp.log.model.LogEntry;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LogSearchRequest {

    private String query;

    private Instant startTime;

    private Instant endTime;

    private List<LogEntry.LogLevel> levels;

    private List<String> services;

    private List<String> hosts;

    private String traceId;

    @Min(0)
    @Builder.Default
    private int page = 0;

    @Min(1)
    @Max(1000)
    @Builder.Default
    private int size = 100;

    @Builder.Default
    private String sortField = "timestamp";

    @Builder.Default
    private SortOrder sortOrder = SortOrder.DESC;

    public enum SortOrder {
        ASC, DESC
    }
}
