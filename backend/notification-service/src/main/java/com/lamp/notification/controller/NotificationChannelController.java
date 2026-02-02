package com.lamp.notification.controller;

import com.lamp.common.dto.ApiResponse;
import com.lamp.notification.dto.NotificationChannelCreateRequest;
import com.lamp.notification.dto.NotificationChannelDto;
import com.lamp.notification.dto.NotificationChannelUpdateRequest;
import com.lamp.notification.dto.TestNotificationRequest;
import com.lamp.notification.model.NotificationChannel;
import com.lamp.notification.repository.NotificationChannelRepository;
import com.lamp.notification.service.NotificationChannelService;
import com.lamp.notification.service.NotificationDispatchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/notification-channels")
@RequiredArgsConstructor
public class NotificationChannelController {

    private final NotificationChannelService channelService;
    private final NotificationDispatchService dispatchService;
    private final NotificationChannelRepository channelRepository;

    private static final UUID DEFAULT_USER_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    @GetMapping
    public ResponseEntity<ApiResponse<List<NotificationChannelDto>>> getChannels(
            @RequestParam(required = false) String type,
            @RequestParam(required = false, defaultValue = "false") boolean enabledOnly) {
        List<NotificationChannelDto> channels;
        if (type != null) {
            channels = channelService.getByType(type);
        } else if (enabledOnly) {
            channels = channelService.getEnabledChannels();
        } else {
            channels = channelService.getAllChannels();
        }
        return ResponseEntity.ok(ApiResponse.success(channels));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<NotificationChannelDto>> getById(@PathVariable UUID id) {
        return channelService.getById(id)
                .map(channel -> ResponseEntity.ok(ApiResponse.success(channel)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<ApiResponse<NotificationChannelDto>> create(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @Valid @RequestBody NotificationChannelCreateRequest request) {
        UUID userUuid = userId != null ? UUID.fromString(userId) : DEFAULT_USER_ID;
        NotificationChannelDto created = channelService.create(request, userUuid);
        return ResponseEntity.ok(ApiResponse.success(created));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<NotificationChannelDto>> update(
            @PathVariable UUID id,
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @Valid @RequestBody NotificationChannelUpdateRequest request) {
        UUID userUuid = userId != null ? UUID.fromString(userId) : DEFAULT_USER_ID;
        return channelService.update(id, request, userUuid)
                .map(channel -> ResponseEntity.ok(ApiResponse.success(channel)))
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable UUID id,
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        UUID userUuid = userId != null ? UUID.fromString(userId) : DEFAULT_USER_ID;
        if (channelService.delete(id, userUuid)) {
            return ResponseEntity.ok(ApiResponse.success(null));
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/{id}/toggle")
    public ResponseEntity<ApiResponse<NotificationChannelDto>> toggleEnabled(
            @PathVariable UUID id,
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        UUID userUuid = userId != null ? UUID.fromString(userId) : DEFAULT_USER_ID;
        return channelService.toggleEnabled(id, userUuid)
                .map(channel -> ResponseEntity.ok(ApiResponse.success(channel)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/test")
    public ResponseEntity<ApiResponse<String>> testNotification(
            @Valid @RequestBody TestNotificationRequest request) {
        NotificationChannel channel = channelRepository.findById(request.getChannelId())
                .orElse(null);
        if (channel == null) {
            return ResponseEntity.notFound().build();
        }
        dispatchService.sendTestNotification(channel, request.getMessage());
        return ResponseEntity.ok(ApiResponse.success("Test notification dispatched"));
    }
}
