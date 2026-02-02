package com.lamp.tracing.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lamp.tracing.dto.SpanDto;
import com.lamp.tracing.dto.TraceDto;
import com.lamp.tracing.dto.TraceSearchRequest;
import com.lamp.tracing.dto.TraceSearchResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriBuilder;

import java.net.URI;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class TraceQueryService {

    private final WebClient jaegerWebClient;
    private final ObjectMapper objectMapper;

    public TraceSearchResponse searchTraces(TraceSearchRequest request) {
        JsonNode response = jaegerWebClient.get()
                .uri(uriBuilder -> buildSearchUri(uriBuilder, request))
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block();

        if (response == null || !response.has("data")) {
            return TraceSearchResponse.builder()
                    .traces(List.of())
                    .total(0)
                    .build();
        }

        List<TraceDto> traces = new ArrayList<>();
        JsonNode dataNode = response.get("data");

        for (JsonNode traceNode : dataNode) {
            traces.add(mapJaegerTrace(traceNode));
        }

        return TraceSearchResponse.builder()
                .traces(traces)
                .total(traces.size())
                .build();
    }

    public TraceDto getTrace(String traceId) {
        JsonNode response = jaegerWebClient.get()
                .uri("/api/traces/{traceId}", traceId)
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block();

        if (response == null || !response.has("data") || response.get("data").isEmpty()) {
            return null;
        }

        return mapJaegerTrace(response.get("data").get(0));
    }

    public List<String> getServices() {
        JsonNode response = jaegerWebClient.get()
                .uri("/api/services")
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block();

        if (response == null || !response.has("data")) {
            return List.of();
        }

        List<String> services = new ArrayList<>();
        for (JsonNode node : response.get("data")) {
            services.add(node.asText());
        }
        return services;
    }

    public List<String> getOperations(String service) {
        JsonNode response = jaegerWebClient.get()
                .uri("/api/services/{service}/operations", service)
                .retrieve()
                .bodyToMono(JsonNode.class)
                .block();

        if (response == null || !response.has("data")) {
            return List.of();
        }

        List<String> operations = new ArrayList<>();
        for (JsonNode node : response.get("data")) {
            if (node.isTextual()) {
                operations.add(node.asText());
            } else if (node.has("name")) {
                operations.add(node.get("name").asText());
            }
        }
        return operations;
    }

    private URI buildSearchUri(UriBuilder uriBuilder, TraceSearchRequest request) {
        uriBuilder.path("/api/traces");

        if (request.getService() != null) {
            uriBuilder.queryParam("service", request.getService());
        }
        if (request.getOperation() != null && !request.getOperation().isEmpty()) {
            uriBuilder.queryParam("operation", request.getOperation());
        }
        if (request.getTags() != null && !request.getTags().isEmpty()) {
            uriBuilder.queryParam("tags", request.getTags());
        }
        if (request.getStartTimeMin() != null) {
            uriBuilder.queryParam("start", request.getStartTimeMin());
        }
        if (request.getStartTimeMax() != null) {
            uriBuilder.queryParam("end", request.getStartTimeMax());
        }
        if (request.getDurationMin() != null) {
            uriBuilder.queryParam("minDuration", request.getDurationMin() + "us");
        }
        if (request.getDurationMax() != null) {
            uriBuilder.queryParam("maxDuration", request.getDurationMax() + "us");
        }
        if (request.getLimit() != null) {
            uriBuilder.queryParam("limit", request.getLimit());
        } else {
            uriBuilder.queryParam("limit", 20);
        }

        return uriBuilder.build();
    }

    private TraceDto mapJaegerTrace(JsonNode traceNode) {
        String traceID = traceNode.get("traceID").asText();

        Map<String, SpanDto.ProcessDto> processes = new HashMap<>();
        if (traceNode.has("processes")) {
            Iterator<Map.Entry<String, JsonNode>> fields = traceNode.get("processes").fields();
            while (fields.hasNext()) {
                Map.Entry<String, JsonNode> entry = fields.next();
                SpanDto.ProcessDto process = SpanDto.ProcessDto.builder()
                        .serviceName(entry.getValue().get("serviceName").asText())
                        .tags(mapKeyValues(entry.getValue().get("tags")))
                        .build();
                processes.put(entry.getKey(), process);
            }
        }

        List<SpanDto> spans = new ArrayList<>();
        Set<String> serviceNames = new HashSet<>();
        long minStartTime = Long.MAX_VALUE;
        long maxEndTime = 0;

        if (traceNode.has("spans")) {
            for (JsonNode spanNode : traceNode.get("spans")) {
                SpanDto span = mapSpan(spanNode, traceID, processes);
                spans.add(span);

                if (span.getServiceName() != null) {
                    serviceNames.add(span.getServiceName());
                }
                if (span.getStartTime() < minStartTime) {
                    minStartTime = span.getStartTime();
                }
                long endTime = span.getStartTime() + span.getDuration();
                if (endTime > maxEndTime) {
                    maxEndTime = endTime;
                }
            }
        }

        // Find root span
        String rootServiceName = null;
        String rootOperationName = null;
        for (SpanDto span : spans) {
            if (span.getParentSpanID() == null || span.getParentSpanID().isEmpty()
                    || "0000000000000000".equals(span.getParentSpanID())) {
                rootServiceName = span.getServiceName();
                rootOperationName = span.getOperationName();
                break;
            }
        }

        return TraceDto.builder()
                .traceID(traceID)
                .spans(spans)
                .processes(processes)
                .spanCount(spans.size())
                .serviceCount(serviceNames.size())
                .duration(maxEndTime > minStartTime ? maxEndTime - minStartTime : 0)
                .rootServiceName(rootServiceName)
                .rootOperationName(rootOperationName)
                .startTime(minStartTime != Long.MAX_VALUE ? minStartTime : 0)
                .build();
    }

    private SpanDto mapSpan(JsonNode spanNode, String traceID, Map<String, SpanDto.ProcessDto> processes) {
        String processID = spanNode.has("processID") ? spanNode.get("processID").asText() : null;
        String serviceName = null;
        if (processID != null && processes.containsKey(processID)) {
            serviceName = processes.get(processID).getServiceName();
        }

        // Determine parent span ID from references
        String parentSpanID = null;
        if (spanNode.has("references")) {
            for (JsonNode ref : spanNode.get("references")) {
                if ("CHILD_OF".equals(ref.get("refType").asText())) {
                    parentSpanID = ref.get("spanID").asText();
                    break;
                }
            }
        }

        // Determine status from tags
        String status = "ok";
        Map<String, Object> tags = new LinkedHashMap<>();
        if (spanNode.has("tags")) {
            for (JsonNode tag : spanNode.get("tags")) {
                String key = tag.get("key").asText();
                Object value = extractTagValue(tag);
                tags.put(key, value);
                if ("error".equals(key) && Boolean.TRUE.equals(value)) {
                    status = "error";
                }
                if ("otel.status_code".equals(key) && "ERROR".equals(value)) {
                    status = "error";
                }
            }
        }

        // Map logs
        List<SpanDto.LogEntry> logs = new ArrayList<>();
        if (spanNode.has("logs")) {
            for (JsonNode logNode : spanNode.get("logs")) {
                logs.add(SpanDto.LogEntry.builder()
                        .timestamp(logNode.get("timestamp").asLong())
                        .fields(mapKeyValues(logNode.get("fields")))
                        .build());
            }
        }

        // Map references
        List<SpanDto.Reference> references = new ArrayList<>();
        if (spanNode.has("references")) {
            for (JsonNode refNode : spanNode.get("references")) {
                references.add(SpanDto.Reference.builder()
                        .refType(refNode.get("refType").asText())
                        .traceID(refNode.get("traceID").asText())
                        .spanID(refNode.get("spanID").asText())
                        .build());
            }
        }

        return SpanDto.builder()
                .traceID(traceID)
                .spanID(spanNode.get("spanID").asText())
                .parentSpanID(parentSpanID)
                .operationName(spanNode.get("operationName").asText())
                .serviceName(serviceName)
                .startTime(spanNode.get("startTime").asLong())
                .duration(spanNode.get("duration").asLong())
                .status(status)
                .tags(tags)
                .logs(logs)
                .references(references)
                .processID(processID)
                .build();
    }

    private List<SpanDto.KeyValue> mapKeyValues(JsonNode arrayNode) {
        if (arrayNode == null || !arrayNode.isArray()) {
            return List.of();
        }
        List<SpanDto.KeyValue> result = new ArrayList<>();
        for (JsonNode node : arrayNode) {
            result.add(SpanDto.KeyValue.builder()
                    .key(node.get("key").asText())
                    .type(node.has("type") ? node.get("type").asText() : "string")
                    .value(extractTagValue(node))
                    .build());
        }
        return result;
    }

    private Object extractTagValue(JsonNode tag) {
        String type = tag.has("type") ? tag.get("type").asText() : "string";
        JsonNode valueNode = tag.get("value");
        if (valueNode == null) return null;

        return switch (type) {
            case "bool" -> valueNode.asBoolean();
            case "int64", "float64" -> valueNode.asLong();
            default -> valueNode.asText();
        };
    }
}
