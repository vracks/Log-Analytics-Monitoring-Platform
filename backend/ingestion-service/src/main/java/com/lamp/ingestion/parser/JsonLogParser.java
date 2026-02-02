package com.lamp.ingestion.parser;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lamp.ingestion.dto.LogIngestionRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class JsonLogParser implements LogParser {

    private final ObjectMapper objectMapper;

    @Override
    public Optional<LogIngestionRequest> parse(String rawLog) {
        try {
            JsonNode root = objectMapper.readTree(rawLog);

            LogIngestionRequest.LogIngestionRequestBuilder builder = LogIngestionRequest.builder();

            // Parse timestamp
            if (root.has("timestamp")) {
                builder.timestamp(Instant.parse(root.get("timestamp").asText()));
            } else if (root.has("@timestamp")) {
                builder.timestamp(Instant.parse(root.get("@timestamp").asText()));
            } else if (root.has("time")) {
                builder.timestamp(Instant.parse(root.get("time").asText()));
            } else {
                builder.timestamp(Instant.now());
            }

            // Parse message
            if (root.has("message")) {
                builder.message(root.get("message").asText());
            } else if (root.has("msg")) {
                builder.message(root.get("msg").asText());
            } else if (root.has("log")) {
                builder.message(root.get("log").asText());
            }

            // Parse level
            if (root.has("level")) {
                builder.level(normalizeLevel(root.get("level").asText()));
            } else if (root.has("severity")) {
                builder.level(normalizeLevel(root.get("severity").asText()));
            } else if (root.has("levelname")) {
                builder.level(normalizeLevel(root.get("levelname").asText()));
            }

            // Parse service/application name
            if (root.has("service")) {
                builder.service(root.get("service").asText());
            } else if (root.has("application")) {
                builder.service(root.get("application").asText());
            } else if (root.has("app")) {
                builder.service(root.get("app").asText());
            }

            // Parse host
            if (root.has("host")) {
                builder.host(root.get("host").asText());
            } else if (root.has("hostname")) {
                builder.host(root.get("hostname").asText());
            }

            // Parse trace context
            if (root.has("traceId")) {
                builder.traceId(root.get("traceId").asText());
            } else if (root.has("trace_id")) {
                builder.traceId(root.get("trace_id").asText());
            }

            if (root.has("spanId")) {
                builder.spanId(root.get("spanId").asText());
            } else if (root.has("span_id")) {
                builder.spanId(root.get("span_id").asText());
            }

            // Parse logger
            if (root.has("logger")) {
                builder.logger(root.get("logger").asText());
            } else if (root.has("logger_name")) {
                builder.logger(root.get("logger_name").asText());
            }

            // Parse thread
            if (root.has("thread")) {
                builder.thread(root.get("thread").asText());
            } else if (root.has("thread_name")) {
                builder.thread(root.get("thread_name").asText());
            }

            // Parse exception
            if (root.has("exception")) {
                builder.exception(root.get("exception").asText());
            } else if (root.has("stack_trace")) {
                builder.exception(root.get("stack_trace").asText());
            } else if (root.has("error")) {
                JsonNode errorNode = root.get("error");
                if (errorNode.isTextual()) {
                    builder.exception(errorNode.asText());
                } else {
                    builder.exception(errorNode.toString());
                }
            }

            // Collect remaining fields as attributes
            Map<String, Object> attributes = new HashMap<>();
            Iterator<String> fieldNames = root.fieldNames();
            while (fieldNames.hasNext()) {
                String fieldName = fieldNames.next();
                if (!isKnownField(fieldName)) {
                    JsonNode value = root.get(fieldName);
                    attributes.put(fieldName, nodeToObject(value));
                }
            }
            if (!attributes.isEmpty()) {
                builder.attributes(attributes);
            }

            return Optional.of(builder.build());
        } catch (Exception e) {
            log.debug("Failed to parse JSON log: {}", e.getMessage());
            return Optional.empty();
        }
    }

    @Override
    public boolean canParse(String rawLog) {
        if (rawLog == null || rawLog.isBlank()) {
            return false;
        }
        String trimmed = rawLog.trim();
        return trimmed.startsWith("{") && trimmed.endsWith("}");
    }

    @Override
    public String getFormat() {
        return "json";
    }

    private String normalizeLevel(String level) {
        if (level == null) {
            return "INFO";
        }
        return switch (level.toUpperCase()) {
            case "TRACE", "FINEST" -> "TRACE";
            case "DEBUG", "FINE" -> "DEBUG";
            case "INFO", "INFORMATION" -> "INFO";
            case "WARN", "WARNING" -> "WARN";
            case "ERROR", "SEVERE" -> "ERROR";
            case "FATAL", "CRITICAL" -> "FATAL";
            default -> "INFO";
        };
    }

    private boolean isKnownField(String fieldName) {
        return switch (fieldName.toLowerCase()) {
            case "timestamp", "@timestamp", "time",
                    "message", "msg", "log",
                    "level", "severity", "levelname",
                    "service", "application", "app",
                    "host", "hostname",
                    "traceid", "trace_id", "spanid", "span_id",
                    "logger", "logger_name",
                    "thread", "thread_name",
                    "exception", "stack_trace", "error" -> true;
            default -> false;
        };
    }

    private Object nodeToObject(JsonNode node) {
        if (node.isTextual()) {
            return node.asText();
        } else if (node.isNumber()) {
            return node.numberValue();
        } else if (node.isBoolean()) {
            return node.asBoolean();
        } else if (node.isNull()) {
            return null;
        } else {
            return node.toString();
        }
    }
}
