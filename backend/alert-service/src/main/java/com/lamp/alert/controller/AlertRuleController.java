package com.lamp.alert.controller;

import com.lamp.alert.dto.AlertRuleCreateRequest;
import com.lamp.alert.dto.AlertRuleDto;
import com.lamp.alert.dto.AlertRuleUpdateRequest;
import com.lamp.alert.service.AlertRuleService;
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
@RequestMapping("/api/v1/alerts/rules")
@RequiredArgsConstructor
public class AlertRuleController {

    private final AlertRuleService alertRuleService;

    private static final UUID DEFAULT_USER_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    @GetMapping
    public ResponseEntity<ApiResponse<List<AlertRuleDto>>> getRules(
            @RequestParam(required = false) String source,
            @RequestParam(required = false) String severity) {
        List<AlertRuleDto> rules;
        if (source != null) {
            rules = alertRuleService.getRulesBySource(source);
        } else if (severity != null) {
            rules = alertRuleService.getRulesBySeverity(severity);
        } else {
            rules = alertRuleService.getAllRules();
        }
        return ResponseEntity.ok(ApiResponse.success(rules));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<AlertRuleDto>> getById(@PathVariable UUID id) {
        return alertRuleService.getById(id)
                .map(rule -> ResponseEntity.ok(ApiResponse.success(rule)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<ApiResponse<AlertRuleDto>> create(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @Valid @RequestBody AlertRuleCreateRequest request) {
        UUID userUuid = userId != null ? UUID.fromString(userId) : DEFAULT_USER_ID;
        AlertRuleDto created = alertRuleService.create(request, userUuid);
        return ResponseEntity.ok(ApiResponse.success(created));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<AlertRuleDto>> update(
            @PathVariable UUID id,
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @Valid @RequestBody AlertRuleUpdateRequest request) {
        UUID userUuid = userId != null ? UUID.fromString(userId) : DEFAULT_USER_ID;
        return alertRuleService.update(id, request, userUuid)
                .map(rule -> ResponseEntity.ok(ApiResponse.success(rule)))
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable UUID id,
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        UUID userUuid = userId != null ? UUID.fromString(userId) : DEFAULT_USER_ID;
        if (alertRuleService.delete(id, userUuid)) {
            return ResponseEntity.ok(ApiResponse.success(null));
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/{id}/toggle")
    public ResponseEntity<ApiResponse<AlertRuleDto>> toggleEnabled(
            @PathVariable UUID id,
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        UUID userUuid = userId != null ? UUID.fromString(userId) : DEFAULT_USER_ID;
        return alertRuleService.toggleEnabled(id, userUuid)
                .map(rule -> ResponseEntity.ok(ApiResponse.success(rule)))
                .orElse(ResponseEntity.notFound().build());
    }
}
