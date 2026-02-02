package com.lamp.log.model;

import com.fasterxml.jackson.annotation.JsonEnumDefaultValue;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class LogEntry {

    private String id;

    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private Instant timestamp;

    private LogLevel level;

    private String message;

    private String service;

    private String host;

    private String source;

    private String traceId;

    private String spanId;

    private String logger;

    private String thread;

    private String exception;

    private Map<String, Object> attributes;

    public enum LogLevel {
        TRACE,
        DEBUG,
        @JsonEnumDefaultValue
        INFO,
        WARN,
        ERROR,
        FATAL
    }
}
