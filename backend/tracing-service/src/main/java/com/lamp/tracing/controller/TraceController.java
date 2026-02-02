package com.lamp.tracing.controller;

import com.lamp.common.dto.ApiResponse;
import com.lamp.tracing.dto.TraceDto;
import com.lamp.tracing.dto.TraceSearchRequest;
import com.lamp.tracing.dto.TraceSearchResponse;
import com.lamp.tracing.service.TraceQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/traces")
@RequiredArgsConstructor
public class TraceController {

    private final TraceQueryService traceQueryService;

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<TraceSearchResponse>> searchTraces(
            @RequestParam(required = false) String service,
            @RequestParam(required = false) String operation,
            @RequestParam(required = false) String tags,
            @RequestParam(required = false) Long startTimeMin,
            @RequestParam(required = false) Long startTimeMax,
            @RequestParam(required = false) Long durationMin,
            @RequestParam(required = false) Long durationMax,
            @RequestParam(required = false, defaultValue = "20") Integer limit) {

        TraceSearchRequest request = TraceSearchRequest.builder()
                .service(service)
                .operation(operation)
                .tags(tags)
                .startTimeMin(startTimeMin)
                .startTimeMax(startTimeMax)
                .durationMin(durationMin)
                .durationMax(durationMax)
                .limit(limit)
                .build();

        TraceSearchResponse response = traceQueryService.searchTraces(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/{traceId}")
    public ResponseEntity<ApiResponse<TraceDto>> getTrace(@PathVariable String traceId) {
        TraceDto trace = traceQueryService.getTrace(traceId);
        if (trace == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(ApiResponse.success(trace));
    }

    @GetMapping("/services")
    public ResponseEntity<ApiResponse<List<String>>> getServices() {
        return ResponseEntity.ok(ApiResponse.success(traceQueryService.getServices()));
    }

    @GetMapping("/services/{service}/operations")
    public ResponseEntity<ApiResponse<List<String>>> getOperations(@PathVariable String service) {
        return ResponseEntity.ok(ApiResponse.success(traceQueryService.getOperations(service)));
    }
}
