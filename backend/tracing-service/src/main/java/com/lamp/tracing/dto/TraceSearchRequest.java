package com.lamp.tracing.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TraceSearchRequest {

    private String service;
    private String operation;
    private String tags;
    private Long startTimeMin;
    private Long startTimeMax;
    private Long durationMin;
    private Long durationMax;
    private Integer limit;
}
