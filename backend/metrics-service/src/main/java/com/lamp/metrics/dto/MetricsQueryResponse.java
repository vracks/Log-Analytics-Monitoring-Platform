package com.lamp.metrics.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class MetricsQueryResponse {

    private String status;
    private String resultType;
    private List<MetricResult> result;
    private String error;
    private String errorType;
    private List<String> warnings;
}
