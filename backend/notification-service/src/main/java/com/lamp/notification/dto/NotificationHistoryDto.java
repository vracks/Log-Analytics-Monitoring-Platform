package com.lamp.notification.dto;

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
public class NotificationHistoryDto {

    private UUID id;
    private UUID alertInstanceId;
    private UUID channelId;
    private String channelType;
    private String channelName;
    private String status;
    private String errorMessage;
    private int retryCount;
    private Instant sentAt;
    private Instant createdAt;
}
