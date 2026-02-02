package com.lamp.log.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lamp.log.config.KafkaConfig;
import com.lamp.log.model.LogEntry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.opensearch.client.opensearch.OpenSearchClient;
import org.opensearch.client.opensearch.core.BulkRequest;
import org.opensearch.client.opensearch.core.BulkResponse;
import org.opensearch.client.opensearch.core.bulk.BulkResponseItem;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class LogIndexingService {

    private final OpenSearchClient openSearchClient;
    private final ObjectMapper objectMapper;
    private final SimpMessagingTemplate messagingTemplate;

    @Value("${opensearch.index.logs}")
    private String logsIndexPrefix;

    private static final DateTimeFormatter INDEX_DATE_FORMAT = DateTimeFormatter
            .ofPattern("yyyy.MM.dd")
            .withZone(ZoneOffset.UTC);

    @KafkaListener(topics = KafkaConfig.LOGS_RAW_TOPIC, groupId = "log-indexer")
    public void consumeAndIndexLog(String message) {
        log.debug("Received log message for indexing");

        try {
            LogEntry entry = objectMapper.readValue(message, LogEntry.class);
            if (entry.getTimestamp() == null) {
                entry.setTimestamp(Instant.now());
            }

            indexLog(entry);
        } catch (Exception e) {
            log.warn("Failed to parse or index log message: {}", message, e);
        }
    }

    public void indexLogs(List<LogEntry> entries) throws IOException {
        BulkRequest.Builder bulkRequest = new BulkRequest.Builder();

        for (LogEntry entry : entries) {
            String indexName = getIndexName(entry.getTimestamp());
            String id = UUID.randomUUID().toString();

            bulkRequest.operations(op -> op
                    .index(idx -> idx
                            .index(indexName)
                            .id(id)
                            .document(entry)));
        }

        BulkResponse response = openSearchClient.bulk(bulkRequest.build());

        if (response.errors()) {
            for (BulkResponseItem item : response.items()) {
                if (item.error() != null) {
                    log.error("Failed to index document: {}", item.error().reason());
                }
            }
        } else {
            log.debug("Successfully indexed {} logs", entries.size());
        }
    }

    public void indexLog(LogEntry entry) throws IOException {
        String indexName = getIndexName(entry.getTimestamp());
        String id = UUID.randomUUID().toString();

        openSearchClient.index(i -> i
                .index(indexName)
                .id(id)
                .document(entry));

        // Broadcast to WebSocket subscribers
        messagingTemplate.convertAndSend("/topic/logs", entry);

        log.debug("Indexed log entry to {}", indexName);
    }

    private String getIndexName(Instant timestamp) {
        return logsIndexPrefix + "-" + INDEX_DATE_FORMAT.format(timestamp != null ? timestamp : Instant.now());
    }
}
