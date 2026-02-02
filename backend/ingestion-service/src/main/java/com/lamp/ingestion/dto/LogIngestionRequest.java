package com.lamp.ingestion.dto;

import jakarta.validation.constraints.NotBlank;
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
public class LogIngestionRequest {

    private Instant timestamp;

    @NotBlank(message = "Message is required")
    private String message;

    private String level;

    private String service;

    private String host;

    private String source;

    private String traceId;

    private String spanId;

    private String logger;

    private String thread;

    private String exception;

    private Map<String, Object> attributes;
}
