package com.lamp.notification.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TestNotificationRequest {

    @NotNull(message = "Channel ID is required")
    private UUID channelId;

    private String message;
}
