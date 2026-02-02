package com.lamp.log.controller;

import com.lamp.common.dto.ApiResponse;
import com.lamp.log.dto.LogSearchRequest;
import com.lamp.log.dto.LogSearchResponse;
import com.lamp.log.model.LogEntry;
import com.lamp.log.service.LogIndexingService;
import com.lamp.log.service.LogSearchService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/v1/logs")
@RequiredArgsConstructor
public class LogController {

    private final LogSearchService logSearchService;
    private final LogIndexingService logIndexingService;

    @PostMapping("/search")
    public ResponseEntity<ApiResponse<LogSearchResponse>> search(@Valid @RequestBody LogSearchRequest request) {
        log.debug("Searching logs with query: {}", request.getQuery());
        LogSearchResponse response = logSearchService.search(request);
        return ResponseEntity.ok(ApiResponse.success(response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<LogEntry>> getById(@PathVariable String id) {
        return logSearchService.getById(id)
                .map(entry -> ResponseEntity.ok(ApiResponse.success(entry)))
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/ingest")
    public ResponseEntity<ApiResponse<Void>> ingest(@RequestBody List<LogEntry> logs) {
        try {
            logIndexingService.indexLogs(logs);
            log.info("Ingested {} logs directly", logs.size());
            return ResponseEntity.ok(ApiResponse.success(null));
        } catch (Exception e) {
            log.error("Failed to ingest logs", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("INT_9001", "Failed to ingest logs"));
        }
    }

    @GetMapping("/services")
    public ResponseEntity<ApiResponse<List<String>>> getServices() {
        // Return list of unique services from recent logs
        LogSearchRequest request = LogSearchRequest.builder()
                .size(1)
                .build();
        LogSearchResponse response = logSearchService.search(request);
        List<String> services = response.getServiceCounts().keySet().stream().sorted().toList();
        return ResponseEntity.ok(ApiResponse.success(services));
    }

    @GetMapping("/levels")
    public ResponseEntity<ApiResponse<List<String>>> getLevels() {
        List<String> levels = List.of("TRACE", "DEBUG", "INFO", "WARN", "ERROR", "FATAL");
        return ResponseEntity.ok(ApiResponse.success(levels));
    }
}
