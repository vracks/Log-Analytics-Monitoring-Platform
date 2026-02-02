package com.lamp.alert.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AlertSilenceDto {

    private UUID id;
    private List<Map<String, String>> matchers;
    private Instant startsAt;
    private Instant endsAt;
    private String comment;
    private UUID createdBy;
    private Instant createdAt;
    private String status;
}
