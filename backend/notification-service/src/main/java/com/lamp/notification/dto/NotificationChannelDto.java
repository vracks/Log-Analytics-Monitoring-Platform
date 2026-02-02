package com.lamp.notification.dto;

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
public class NotificationChannelDto {

    private UUID id;
    private String name;
    private String type;
    private Map<String, Object> config;
    private boolean isDefault;
    private boolean enabled;
    private UUID createdBy;
    private Instant createdAt;
    private Instant updatedAt;
}
