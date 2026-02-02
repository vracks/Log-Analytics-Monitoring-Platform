package com.lamp.metrics.controller;

import com.lamp.common.dto.ApiResponse;
import com.lamp.metrics.dto.*;
import com.lamp.metrics.service.MetricsQueryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/metrics")
@RequiredArgsConstructor
public class MetricsController {

    private final MetricsQueryService metricsQueryService;

    @PostMapping("/query")
    public ResponseEntity<ApiResponse<MetricsQueryResponse>> instantQuery(
            @Valid @RequestBody MetricsQueryRequest request) {
        log.info("Received instant query request: {}", request.getQuery());

        MetricsQueryResponse result = metricsQueryService.instantQuery(
                request.getQuery(),
                request.getTime(),
                request.getTimeout()
        );

        if ("error".equals(result.getStatus())) {
            return ResponseEntity.badRequest().body(ApiResponse.error("QUERY_ERROR", result.getError()));
        }

        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @PostMapping("/query_range")
    public ResponseEntity<ApiResponse<MetricsQueryResponse>> rangeQuery(
            @Valid @RequestBody MetricsQueryRequest request) {
        log.info("Received range query request: {} from {} to {}",
                request.getQuery(), request.getStart(), request.getEnd());

        if (request.getStart() == null || request.getEnd() == null) {
            return ResponseEntity.badRequest()
                    .body(ApiResponse.error("INVALID_REQUEST", "Start and end times are required for range queries"));
        }

        MetricsQueryResponse result = metricsQueryService.rangeQuery(
                request.getQuery(),
                request.getStart(),
                request.getEnd(),
                request.getStep(),
                request.getTimeout()
        );

        if ("error".equals(result.getStatus())) {
            return ResponseEntity.badRequest().body(ApiResponse.error("QUERY_ERROR", result.getError()));
        }

        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/labels")
    public ResponseEntity<ApiResponse<LabelValuesResponse>> getLabels(
            @RequestParam(required = false) Instant start,
            @RequestParam(required = false) Instant end) {
        log.info("Received get labels request from {} to {}", start, end);

        LabelValuesResponse result = metricsQueryService.getLabels(start, end);

        if ("error".equals(result.getStatus())) {
            return ResponseEntity.badRequest().body(ApiResponse.error("LABELS_ERROR", result.getError()));
        }

        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/label/{name}/values")
    public ResponseEntity<ApiResponse<LabelValuesResponse>> getLabelValues(
            @PathVariable String name,
            @RequestParam(required = false) Instant start,
            @RequestParam(required = false) Instant end) {
        log.info("Received get label values request for {} from {} to {}", name, start, end);

        LabelValuesResponse result = metricsQueryService.getLabelValues(name, start, end);

        if ("error".equals(result.getStatus())) {
            return ResponseEntity.badRequest().body(ApiResponse.error("LABEL_VALUES_ERROR", result.getError()));
        }

        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/series")
    public ResponseEntity<ApiResponse<MetricsQueryResponse>> getSeries(
            @RequestParam(value = "match[]", required = false) List<String> match,
            @RequestParam(required = false) Instant start,
            @RequestParam(required = false) Instant end) {
        log.info("Received get series request for match {} from {} to {}", match, start, end);

        MetricsQueryResponse result = metricsQueryService.getSeries(match, start, end);

        if ("error".equals(result.getStatus())) {
            return ResponseEntity.badRequest().body(ApiResponse.error("SERIES_ERROR", result.getError()));
        }

        return ResponseEntity.ok(ApiResponse.success(result));
    }

    @GetMapping("/targets")
    public ResponseEntity<ApiResponse<TargetsResponse>> getTargets(
            @RequestParam(required = false) String state) {
        log.info("Received get targets request with state {}", state);

        TargetsResponse result = metricsQueryService.getTargets(state);

        if ("error".equals(result.getStatus())) {
            return ResponseEntity.badRequest().body(ApiResponse.error("TARGETS_ERROR", result.getError()));
        }

        return ResponseEntity.ok(ApiResponse.success(result));
    }
}
