package com.lamp.dashboard.controller;

import com.lamp.common.dto.ApiResponse;
import com.lamp.dashboard.dto.DashboardCreateRequest;
import com.lamp.dashboard.dto.DashboardDto;
import com.lamp.dashboard.dto.DashboardUpdateRequest;
import com.lamp.dashboard.service.DashboardService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/dashboards")
@RequiredArgsConstructor
public class DashboardController {

    private final DashboardService dashboardService;

    // Default user ID for development when no auth is available
    private static final UUID DEFAULT_USER_ID = UUID.fromString("00000000-0000-0000-0000-000000000001");

    @GetMapping
    public ResponseEntity<ApiResponse<List<DashboardDto>>> getDashboards(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @RequestParam(required = false) String search) {
        UUID userUuid = userId != null ? UUID.fromString(userId) : DEFAULT_USER_ID;
        List<DashboardDto> dashboards = dashboardService.getDashboards(userUuid, search);
        return ResponseEntity.ok(ApiResponse.success(dashboards));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<DashboardDto>> getById(@PathVariable UUID id) {
        return dashboardService.getById(id)
                .map(dashboard -> ResponseEntity.ok(ApiResponse.success(dashboard)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/slug/{slug}")
    public ResponseEntity<ApiResponse<DashboardDto>> getBySlug(@PathVariable String slug) {
        return dashboardService.getBySlug(slug)
                .map(dashboard -> ResponseEntity.ok(ApiResponse.success(dashboard)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<ApiResponse<DashboardDto>> create(
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @Valid @RequestBody DashboardCreateRequest request) {
        UUID userUuid = userId != null ? UUID.fromString(userId) : DEFAULT_USER_ID;
        DashboardDto created = dashboardService.create(request, userUuid);
        return ResponseEntity.ok(ApiResponse.success(created));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<DashboardDto>> update(
            @PathVariable UUID id,
            @RequestHeader(value = "X-User-Id", required = false) String userId,
            @Valid @RequestBody DashboardUpdateRequest request) {
        UUID userUuid = userId != null ? UUID.fromString(userId) : DEFAULT_USER_ID;
        return dashboardService.update(id, request, userUuid)
                .map(dashboard -> ResponseEntity.ok(ApiResponse.success(dashboard)))
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @PathVariable UUID id,
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        UUID userUuid = userId != null ? UUID.fromString(userId) : DEFAULT_USER_ID;
        if (dashboardService.delete(id, userUuid)) {
            return ResponseEntity.ok(ApiResponse.success(null));
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/{id}/star")
    public ResponseEntity<ApiResponse<DashboardDto>> toggleStar(
            @PathVariable UUID id,
            @RequestHeader(value = "X-User-Id", required = false) String userId) {
        UUID userUuid = userId != null ? UUID.fromString(userId) : DEFAULT_USER_ID;
        return dashboardService.toggleStar(id, userUuid)
                .map(dashboard -> ResponseEntity.ok(ApiResponse.success(dashboard)))
                .orElse(ResponseEntity.notFound().build());
    }
}
