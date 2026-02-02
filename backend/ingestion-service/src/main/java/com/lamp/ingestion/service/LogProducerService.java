package com.lamp.ingestion.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lamp.ingestion.dto.LogIngestionRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.concurrent.CompletableFuture;

@Slf4j
@Service
@RequiredArgsConstructor
public class LogProducerService {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Value("${ingestion.kafka.topic}")
    private String topic;

    public CompletableFuture<SendResult<String, String>> sendLog(LogIngestionRequest logRequest) {
        try {
            // Ensure timestamp is set
            if (logRequest.getTimestamp() == null) {
                logRequest.setTimestamp(Instant.now());
            }

            // Normalize level
            if (logRequest.getLevel() == null) {
                logRequest.setLevel("INFO");
            } else {
                logRequest.setLevel(logRequest.getLevel().toUpperCase());
            }

            String key = logRequest.getService() != null ? logRequest.getService() : "unknown";
            String value = objectMapper.writeValueAsString(logRequest);

            CompletableFuture<SendResult<String, String>> future = kafkaTemplate.send(topic, key, value);

            future.whenComplete((result, ex) -> {
                if (ex != null) {
                    log.error("Failed to send log to Kafka: {}", ex.getMessage());
                } else {
                    log.debug("Log sent to Kafka partition {} offset {}",
                            result.getRecordMetadata().partition(),
                            result.getRecordMetadata().offset());
                }
            });

            return future;
        } catch (Exception e) {
            log.error("Failed to serialize log entry", e);
            return CompletableFuture.failedFuture(e);
        }
    }
}
