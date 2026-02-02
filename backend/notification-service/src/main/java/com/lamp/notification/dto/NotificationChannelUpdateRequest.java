package com.lamp.notification.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationChannelUpdateRequest {

    private String name;
    private String type;
    private Map<String, Object> config;
    private Boolean isDefault;
    private Boolean enabled;
}
