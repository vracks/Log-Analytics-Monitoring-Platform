package com.lamp.notification.controller;

import com.lamp.common.dto.ApiResponse;
import com.lamp.notification.dto.NotificationHistoryDto;
import com.lamp.notification.service.NotificationHistoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/notifications/history")
@RequiredArgsConstructor
public class NotificationHistoryController {

    private final NotificationHistoryService historyService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<NotificationHistoryDto>>> getHistory(
            @RequestParam(required = false) UUID alertInstanceId,
            @RequestParam(required = false) UUID channelId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Instant startTime,
            @RequestParam(required = false) Instant endTime) {
        List<NotificationHistoryDto> history;
        if (alertInstanceId != null) {
            history = historyService.getByAlertInstance(alertInstanceId);
        } else if (channelId != null) {
            history = historyService.getByChannel(channelId);
        } else if (status != null) {
            history = historyService.getByStatus(status);
        } else if (startTime != null && endTime != null) {
            history = historyService.getByTimeRange(startTime, endTime);
        } else {
            history = historyService.getAll();
        }
        return ResponseEntity.ok(ApiResponse.success(history));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<NotificationHistoryDto>> getById(@PathVariable UUID id) {
        return historyService.getById(id)
                .map(h -> ResponseEntity.ok(ApiResponse.success(h)))
                .orElse(ResponseEntity.notFound().build());
    }
}
