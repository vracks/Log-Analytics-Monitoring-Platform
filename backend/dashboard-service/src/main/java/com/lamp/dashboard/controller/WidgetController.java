package com.lamp.dashboard.controller;

import com.lamp.common.dto.ApiResponse;
import com.lamp.dashboard.dto.WidgetCreateRequest;
import com.lamp.dashboard.dto.WidgetDto;
import com.lamp.dashboard.dto.WidgetUpdateRequest;
import com.lamp.dashboard.service.WidgetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/widgets")
@RequiredArgsConstructor
public class WidgetController {

    private final WidgetService widgetService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<WidgetDto>>> getWidgets(
            @RequestParam(required = false) UUID dashboardId) {
        if (dashboardId == null) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("INVALID_REQUEST", "Dashboard ID is required"));
        }
        List<WidgetDto> widgets = widgetService.getWidgetsByDashboard(dashboardId);
        return ResponseEntity.ok(ApiResponse.success(widgets));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<WidgetDto>> getById(@PathVariable UUID id) {
        return widgetService.getById(id)
                .map(widget -> ResponseEntity.ok(ApiResponse.success(widget)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping
    public ResponseEntity<ApiResponse<WidgetDto>> create(
            @Valid @RequestBody WidgetCreateRequest request) {
        return widgetService.create(request)
                .map(widget -> ResponseEntity.ok(ApiResponse.success(widget)))
                .orElse(ResponseEntity.badRequest()
                        .body(ApiResponse.error("INVALID_DASHBOARD", "Dashboard not found")));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<WidgetDto>> update(
            @PathVariable UUID id,
            @Valid @RequestBody WidgetUpdateRequest request) {
        return widgetService.update(id, request)
                .map(widget -> ResponseEntity.ok(ApiResponse.success(widget)))
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        if (widgetService.delete(id)) {
            return ResponseEntity.ok(ApiResponse.success(null));
        }
        return ResponseEntity.notFound().build();
    }
}
