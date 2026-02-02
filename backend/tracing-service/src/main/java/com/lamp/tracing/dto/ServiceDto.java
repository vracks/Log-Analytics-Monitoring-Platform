package com.lamp.tracing.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ServiceDto {

    private UUID id;
    private String name;
    private String displayName;
    private String description;
    private String owner;
    private String team;
    private Map<String, String> tags;
    private Map<String, String> metadata;
    private Instant firstSeenAt;
    private Instant lastSeenAt;
}
