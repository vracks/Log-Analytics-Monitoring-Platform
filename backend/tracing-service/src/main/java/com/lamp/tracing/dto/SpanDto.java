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
public class SpanDto {

    private String traceID;
    private String spanID;
    private String parentSpanID;
    private String operationName;
    private String serviceName;
    private long startTime;
    private long duration;
    private String status;
    private Map<String, Object> tags;
    private List<LogEntry> logs;
    private List<Reference> references;
    private String processID;
    private Map<String, ProcessDto> processes;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class LogEntry {
        private long timestamp;
        private List<KeyValue> fields;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class Reference {
        private String refType;
        private String traceID;
        private String spanID;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class KeyValue {
        private String key;
        private String type;
        private Object value;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ProcessDto {
        private String serviceName;
        private List<KeyValue> tags;
    }
}
