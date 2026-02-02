package com.lamp.tracing.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ServiceOperationDto {

    private UUID id;
    private UUID serviceId;
    private String name;
    private String spanKind;
    private Instant firstSeenAt;
    private Instant lastSeenAt;
}
