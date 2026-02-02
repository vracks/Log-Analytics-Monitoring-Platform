package com.lamp.ingestion.controller;

import com.lamp.ingestion.dto.LogIngestionRequest;
import com.lamp.ingestion.service.LogParserService;
import com.lamp.ingestion.service.LogProducerService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
@RestController
@RequestMapping("/api/v1/ingest")
@RequiredArgsConstructor
public class IngestionController {

    private final LogProducerService logProducerService;
    private final LogParserService logParserService;

    /**
     * Ingest a single structured log entry
     */
    @PostMapping("/log")
    public ResponseEntity<Map<String, Object>> ingestLog(
            @Valid @RequestBody LogIngestionRequest request,
            HttpServletRequest httpRequest) {

        // Set defaults
        if (request.getTimestamp() == null) {
            request.setTimestamp(Instant.now());
        }
        if (request.getHost() == null) {
            request.setHost(httpRequest.getRemoteAddr());
        }

        logProducerService.sendLog(request);

        return ResponseEntity.accepted().body(Map.of(
                "success", true,
                "message", "Log accepted for processing"
        ));
    }

    /**
     * Ingest multiple structured log entries
     */
    @PostMapping("/logs")
    public ResponseEntity<Map<String, Object>> ingestLogs(
            @Valid @RequestBody List<LogIngestionRequest> requests,
            HttpServletRequest httpRequest) {

        String remoteAddr = httpRequest.getRemoteAddr();
        AtomicInteger count = new AtomicInteger(0);

        requests.forEach(request -> {
            if (request.getTimestamp() == null) {
                request.setTimestamp(Instant.now());
            }
            if (request.getHost() == null) {
                request.setHost(remoteAddr);
            }
            count.incrementAndGet();
            logProducerService.sendLog(request);
        });

        log.info("Accepted {} logs for ingestion from {}", count.get(), remoteAddr);

        return ResponseEntity.accepted().body(Map.of(
                "success", true,
                "message", "Logs accepted for processing",
                "count", count.get()
        ));
    }

    /**
     * Ingest raw text logs (will be parsed)
     */
    @PostMapping("/raw")
    public ResponseEntity<Map<String, Object>> ingestRaw(
            @RequestBody String rawLogs,
            @RequestParam(required = false) String service,
            @RequestParam(required = false) String host,
            HttpServletRequest httpRequest) {

        String effectiveHost = host != null ? host : httpRequest.getRemoteAddr();
        String effectiveService = service != null ? service : "unknown";

        String[] lines = rawLogs.split("\\R");
        AtomicInteger count = new AtomicInteger(0);

        for (String line : lines) {
            if (line.isBlank()) {
                continue;
            }

            LogIngestionRequest request = logParserService.parse(line, effectiveService, effectiveHost);
            logProducerService.sendLog(request);
            count.incrementAndGet();
        }

        log.info("Accepted {} raw logs for ingestion from {} (service: {})", count.get(), effectiveHost, effectiveService);

        return ResponseEntity.accepted().body(Map.of(
                "success", true,
                "message", "Raw logs accepted for processing",
                "count", count.get()
        ));
    }

    /**
     * Health check endpoint
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "service", "ingestion-service"
        ));
    }
}
