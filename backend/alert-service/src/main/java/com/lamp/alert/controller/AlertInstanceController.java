package com.lamp.alert.controller;

import com.lamp.alert.dto.AlertInstanceDto;
import com.lamp.alert.dto.AlertStatsDto;
import com.lamp.alert.service.AlertInstanceService;
import com.lamp.common.dto.ApiResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/alerts/instances")
@RequiredArgsConstructor
public class AlertInstanceController {

    private final AlertInstanceService alertInstanceService;

    private static final UUID DEFAULT_USER_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    @GetMapping
    public ResponseEntity<ApiResponse<List<AlertInstanceDto>>> getInstances(
            @RequestParam(required = false) String status,
            @RequestParam(required = false) List<String> statuses,
            @RequestParam(required = false) UUID ruleId,
            @RequestParam(required = false) Instant startTime,
            @RequestParam(required = false) Instant endTime) {
        List<AlertInstanceDto> instances;
        if (ruleId != null) {
            instances = alertInstanceService.getByRuleId(ruleId);
        } else if (statuses != null && !statuses.isEmpty()) {
            instances = alertInstanceService.getByStatuses(statuses);
        } else if (status != null) {
            instances = alertInstanceService.getByStatus(status);
        } else if (startTime != null && endTime != null) {
            instances = alertInstanceService.getByTimeRange(startTime, endTime);
        } else {
            instances = alertInstanceService.getAllInstances();
        }
        return ResponseEntity.ok(ApiResponse.success(instances));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AlertInstanceDto>> getById(@PathVariable UUID id) {
        return alertInstanceService.getById(id)
                .map(instance -> ResponseEntity.ok(ApiResponse.success(instance)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/acknowledge")
    public ResponseEntity<ApiResponse<AlertInstanceDto>> acknowledge(
            @PathVariable UUID id,
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        UUID userUuid = userId != null ? UUID.fromString(userId) : DEFAULT_USER_ID;
        AlertInstanceDto acknowledged = alertInstanceService.acknowledge(id, userUuid);
        return ResponseEntity.ok(ApiResponse.success(acknowledged));
    }

    @PostMapping("/{id}/resolve")
    public ResponseEntity<ApiResponse<AlertInstanceDto>> resolve(
            @PathVariable UUID id,
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        UUID userUuid = userId != null ? UUID.fromString(userId) : DEFAULT_USER_ID;
        AlertInstanceDto resolved = alertInstanceService.resolve(id, userUuid);
        return ResponseEntity.ok(ApiResponse.success(resolved));
    }

    @PostMapping("/{id}/silence")
    public ResponseEntity<ApiResponse<AlertInstanceDto>> silence(@PathVariable UUID id) {
        AlertInstanceDto silenced = alertInstanceService.silence(id);
        return ResponseEntity.ok(ApiResponse.success(silenced));
    }

    @GetMapping("/stats")
    public ResponseEntity<ApiResponse<AlertStatsDto>> getStats() {
        AlertStatsDto stats = alertInstanceService.getStats();
        return ResponseEntity.ok(ApiResponse.success(stats));
    }
}
