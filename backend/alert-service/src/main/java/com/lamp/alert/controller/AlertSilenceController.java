package com.lamp.alert.controller;

import com.lamp.alert.dto.AlertSilenceCreateRequest;
import com.lamp.alert.dto.AlertSilenceDto;
import com.lamp.alert.service.AlertSilenceService;
import com.lamp.common.dto.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/alerts/silences")
@RequiredArgsConstructor
public class AlertSilenceController {

    private final AlertSilenceService alertSilenceService;

    private static final UUID DEFAULT_USER_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    @GetMapping
    public ResponseEntity<ApiResponse<List<AlertSilenceDto>>> getSilences(
            @RequestParam(required = false, defaultValue = "false") boolean activeOnly) {
        List<AlertSilenceDto> silences;
        if (activeOnly) {
            silences = alertSilenceService.getActiveSilences();
        } else {
            silences = alertSilenceService.getAllSilences();
        }
        return ResponseEntity.ok(ApiResponse.success(silences));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AlertSilenceDto>> getById(@PathVariable UUID id) {
        return alertSilenceService.getById(id)
                .map(silence -> ResponseEntity.ok(ApiResponse.success(silence)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<ApiResponse<AlertSilenceDto>> create(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @Valid @RequestBody AlertSilenceCreateRequest request) {
        UUID userUuid = userId != null ? UUID.fromString(userId) : DEFAULT_USER_ID;
        AlertSilenceDto created = alertSilenceService.create(request, userUuid);
        return ResponseEntity.ok(ApiResponse.success(created));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable UUID id,
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        UUID userUuid = userId != null ? UUID.fromString(userId) : DEFAULT_USER_ID;
        if (alertSilenceService.delete(id, userUuid)) {
            return ResponseEntity.ok(ApiResponse.success(null));
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/{id}/expire")
    public ResponseEntity<ApiResponse<AlertSilenceDto>> expire(
            @PathVariable UUID id,
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        UUID userUuid = userId != null ? UUID.fromString(userId) : DEFAULT_USER_ID;
        return alertSilenceService.expire(id, userUuid)
                .map(silence -> ResponseEntity.ok(ApiResponse.success(silence)))
                .orElse(ResponseEntity.notFound().build());
    }
}
