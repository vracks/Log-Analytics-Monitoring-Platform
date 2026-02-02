package com.lamp.tracing.dto;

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
public class TraceDto {

    private String traceID;
    private List<SpanDto> spans;
    private Map<String, SpanDto.ProcessDto> processes;
    private int spanCount;
    private int serviceCount;
    private long duration;
    private String rootServiceName;
    private String rootOperationName;
    private long startTime;
}
