package com.lamp.alert.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlertSilenceCreateRequest {

    @NotEmpty(message = "Matchers are required")
    private List<Map<String, String>> matchers;

    @NotNull(message = "Start time is required")
    private Instant startsAt;

    @NotNull(message = "End time is required")
    private Instant endsAt;

    private String comment;
}
