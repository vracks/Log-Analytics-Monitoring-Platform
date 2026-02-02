package com.lamp.metrics.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MetricsQueryRequest {

    @NotBlank(message = "Query is required")
    private String query;

    private Instant time;

    private Instant start;

    private Instant end;

    private String step;

    private Integer timeout;
}
