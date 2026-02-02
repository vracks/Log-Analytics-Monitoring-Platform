package com.lamp.metrics.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.lamp.metrics.dto.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.StreamSupport;

@Slf4j
@Service
@RequiredArgsConstructor
public class MetricsQueryService {

    private final WebClient prometheusWebClient;
    private final ObjectMapper objectMapper;

    public MetricsQueryResponse instantQuery(String query, Instant time, Integer timeout) {
        log.debug("Executing instant query: {}", query);

        try {
            var uriBuilder = prometheusWebClient.get()
                    .uri(uriComponentsBuilder -> {
                        uriComponentsBuilder.path("/api/v1/query").queryParam("query", query);
                        if (time != null) {
                            uriComponentsBuilder.queryParam("time", time.getEpochSecond());
                        }
                        if (timeout != null) {
                            uriComponentsBuilder.queryParam("timeout", timeout + "s");
                        }
                        return uriComponentsBuilder.build();
                    });

            JsonNode response = uriBuilder
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .block();

            return parseQueryResponse(response);
        } catch (WebClientResponseException e) {
            log.error("Prometheus query failed: {}", e.getResponseBodyAsString(), e);
            return MetricsQueryResponse.builder()
                    .status("error")
                    .error(e.getResponseBodyAsString())
                    .errorType("prometheus_error")
                    .build();
        } catch (Exception e) {
            log.error("Error executing instant query", e);
            return MetricsQueryResponse.builder()
                    .status("error")
                    .error(e.getMessage())
                    .errorType("internal_error")
                    .build();
        }
    }

    public MetricsQueryResponse rangeQuery(String query, Instant start, Instant end, String step, Integer timeout) {
        log.debug("Executing range query: {} from {} to {} step {}", query, start, end, step);

        try {
            JsonNode response = prometheusWebClient.get()
                    .uri(uriComponentsBuilder -> {
                        uriComponentsBuilder.path("/api/v1/query_range")
                                .queryParam("query", query)
                                .queryParam("start", start.getEpochSecond())
                                .queryParam("end", end.getEpochSecond())
                                .queryParam("step", step != null ? step : "15s");
                        if (timeout != null) {
                            uriComponentsBuilder.queryParam("timeout", timeout + "s");
                        }
                        return uriComponentsBuilder.build();
                    })
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .block();

            return parseQueryResponse(response);
        } catch (WebClientResponseException e) {
            log.error("Prometheus range query failed: {}", e.getResponseBodyAsString(), e);
            return MetricsQueryResponse.builder()
                    .status("error")
                    .error(e.getResponseBodyAsString())
                    .errorType("prometheus_error")
                    .build();
        } catch (Exception e) {
            log.error("Error executing range query", e);
            return MetricsQueryResponse.builder()
                    .status("error")
                    .error(e.getMessage())
                    .errorType("internal_error")
                    .build();
        }
    }

    public LabelValuesResponse getLabels(Instant start, Instant end) {
        log.debug("Getting labels from {} to {}", start, end);

        try {
            JsonNode response = prometheusWebClient.get()
                    .uri(uriComponentsBuilder -> {
                        uriComponentsBuilder.path("/api/v1/labels");
                        if (start != null) {
                            uriComponentsBuilder.queryParam("start", start.getEpochSecond());
                        }
                        if (end != null) {
                            uriComponentsBuilder.queryParam("end", end.getEpochSecond());
                        }
                        return uriComponentsBuilder.build();
                    })
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .block();

            return parseLabelResponse(response);
        } catch (WebClientResponseException e) {
            log.error("Failed to get labels: {}", e.getResponseBodyAsString(), e);
            return LabelValuesResponse.builder()
                    .status("error")
                    .error(e.getResponseBodyAsString())
                    .errorType("prometheus_error")
                    .build();
        } catch (Exception e) {
            log.error("Error getting labels", e);
            return LabelValuesResponse.builder()
                    .status("error")
                    .error(e.getMessage())
                    .errorType("internal_error")
                    .build();
        }
    }

    public LabelValuesResponse getLabelValues(String labelName, Instant start, Instant end) {
        log.debug("Getting values for label: {} from {} to {}", labelName, start, end);

        try {
            JsonNode response = prometheusWebClient.get()
                    .uri(uriComponentsBuilder -> {
                        uriComponentsBuilder.path("/api/v1/label/{labelName}/values");
                        if (start != null) {
                            uriComponentsBuilder.queryParam("start", start.getEpochSecond());
                        }
                        if (end != null) {
                            uriComponentsBuilder.queryParam("end", end.getEpochSecond());
                        }
                        return uriComponentsBuilder.build(labelName);
                    })
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .block();

            return parseLabelResponse(response);
        } catch (WebClientResponseException e) {
            log.error("Failed to get label values for {}: {}", labelName, e.getResponseBodyAsString(), e);
            return LabelValuesResponse.builder()
                    .status("error")
                    .error(e.getResponseBodyAsString())
                    .errorType("prometheus_error")
                    .build();
        } catch (Exception e) {
            log.error("Error getting label values for {}", labelName, e);
            return LabelValuesResponse.builder()
                    .status("error")
                    .error(e.getMessage())
                    .errorType("internal_error")
                    .build();
        }
    }

    public MetricsQueryResponse getSeries(List<String> match, Instant start, Instant end) {
        log.debug("Getting series for match: {} from {} to {}", match, start, end);

        try {
            JsonNode response = prometheusWebClient.get()
                    .uri(uriComponentsBuilder -> {
                        uriComponentsBuilder.path("/api/v1/series");
                        if (match != null && !match.isEmpty()) {
                            match.forEach(m -> uriComponentsBuilder.queryParam("match[]", m));
                        }
                        if (start != null) {
                            uriComponentsBuilder.queryParam("start", start.getEpochSecond());
                        }
                        if (end != null) {
                            uriComponentsBuilder.queryParam("end", end.getEpochSecond());
                        }
                        return uriComponentsBuilder.build();
                    })
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .block();

            return parseSeriesResponse(response);
        } catch (WebClientResponseException e) {
            log.error("Failed to get series: {}", e.getResponseBodyAsString(), e);
            return MetricsQueryResponse.builder()
                    .status("error")
                    .error(e.getResponseBodyAsString())
                    .errorType("prometheus_error")
                    .build();
        } catch (Exception e) {
            log.error("Error getting series", e);
            return MetricsQueryResponse.builder()
                    .status("error")
                    .error(e.getMessage())
                    .errorType("internal_error")
                    .build();
        }
    }

    public TargetsResponse getTargets(String state) {
        log.debug("Getting targets with state: {}", state);

        try {
            JsonNode response = prometheusWebClient.get()
                    .uri(uriComponentsBuilder -> {
                        uriComponentsBuilder.path("/api/v1/targets");
                        if (state != null && !state.isEmpty()) {
                            uriComponentsBuilder.queryParam("state", state);
                        }
                        return uriComponentsBuilder.build();
                    })
                    .retrieve()
                    .bodyToMono(JsonNode.class)
                    .block();

            return parseTargetsResponse(response);
        } catch (WebClientResponseException e) {
            log.error("Failed to get targets: {}", e.getResponseBodyAsString(), e);
            return TargetsResponse.builder()
                    .status("error")
                    .error(e.getResponseBodyAsString())
                    .errorType("prometheus_error")
                    .build();
        } catch (Exception e) {
            log.error("Error getting targets", e);
            return TargetsResponse.builder()
                    .status("error")
                    .error(e.getMessage())
                    .errorType("internal_error")
                    .build();
        }
    }

    private MetricsQueryResponse parseQueryResponse(JsonNode response) {
        if (response == null) {
            return MetricsQueryResponse.builder()
                    .status("error")
                    .error("Empty response from Prometheus")
                    .errorType("empty_response")
                    .build();
        }

        String status = response.path("status").asText();
        if ("error".equals(status)) {
            return MetricsQueryResponse.builder()
                    .status(status)
                    .error(response.path("error").asText())
                    .errorType(response.path("errorType").asText())
                    .build();
        }

        JsonNode data = response.path("data");
        String resultType = data.path("resultType").asText();
        List<MetricResult> results = new ArrayList<>();

        JsonNode resultArray = data.path("result");
        if (resultArray.isArray()) {
            for (JsonNode node : resultArray) {
                MetricResult.MetricResultBuilder resultBuilder = MetricResult.builder();

                JsonNode metricNode = node.path("metric");
                if (!metricNode.isMissingNode()) {
                    Map<String, String> metric = new HashMap<>();
                    metricNode.fields().forEachRemaining(entry ->
                            metric.put(entry.getKey(), entry.getValue().asText()));
                    resultBuilder.metric(metric);
                }

                JsonNode valueNode = node.path("value");
                if (!valueNode.isMissingNode() && valueNode.isArray()) {
                    List<Object> value = new ArrayList<>();
                    value.add(valueNode.get(0).asDouble());
                    value.add(valueNode.get(1).asText());
                    resultBuilder.value(value);
                }

                JsonNode valuesNode = node.path("values");
                if (!valuesNode.isMissingNode() && valuesNode.isArray()) {
                    List<List<Object>> values = new ArrayList<>();
                    for (JsonNode valueArray : valuesNode) {
                        List<Object> point = new ArrayList<>();
                        point.add(valueArray.get(0).asDouble());
                        point.add(valueArray.get(1).asText());
                        values.add(point);
                    }
                    resultBuilder.values(values);
                }

                results.add(resultBuilder.build());
            }
        }

        List<String> warnings = null;
        JsonNode warningsNode = response.path("warnings");
        if (warningsNode.isArray()) {
            warnings = StreamSupport.stream(warningsNode.spliterator(), false)
                    .map(JsonNode::asText)
                    .collect(Collectors.toList());
        }

        return MetricsQueryResponse.builder()
                .status(status)
                .resultType(resultType)
                .result(results)
                .warnings(warnings)
                .build();
    }

    private LabelValuesResponse parseLabelResponse(JsonNode response) {
        if (response == null) {
            return LabelValuesResponse.builder()
                    .status("error")
                    .error("Empty response from Prometheus")
                    .errorType("empty_response")
                    .build();
        }

        String status = response.path("status").asText();
        if ("error".equals(status)) {
            return LabelValuesResponse.builder()
                    .status(status)
                    .error(response.path("error").asText())
                    .errorType(response.path("errorType").asText())
                    .build();
        }

        List<String> data = new ArrayList<>();
        JsonNode dataNode = response.path("data");
        if (dataNode.isArray()) {
            for (JsonNode node : dataNode) {
                data.add(node.asText());
            }
        }

        return LabelValuesResponse.builder()
                .status(status)
                .data(data)
                .build();
    }

    private MetricsQueryResponse parseSeriesResponse(JsonNode response) {
        if (response == null) {
            return MetricsQueryResponse.builder()
                    .status("error")
                    .error("Empty response from Prometheus")
                    .errorType("empty_response")
                    .build();
        }

        String status = response.path("status").asText();
        if ("error".equals(status)) {
            return MetricsQueryResponse.builder()
                    .status(status)
                    .error(response.path("error").asText())
                    .errorType(response.path("errorType").asText())
                    .build();
        }

        List<MetricResult> results = new ArrayList<>();
        JsonNode dataArray = response.path("data");
        if (dataArray.isArray()) {
            for (JsonNode node : dataArray) {
                Map<String, String> metric = new HashMap<>();
                node.fields().forEachRemaining(entry ->
                        metric.put(entry.getKey(), entry.getValue().asText()));
                results.add(MetricResult.builder().metric(metric).build());
            }
        }

        return MetricsQueryResponse.builder()
                .status(status)
                .result(results)
                .build();
    }

    private TargetsResponse parseTargetsResponse(JsonNode response) {
        if (response == null) {
            return TargetsResponse.builder()
                    .status("error")
                    .error("Empty response from Prometheus")
                    .errorType("empty_response")
                    .build();
        }

        String status = response.path("status").asText();
        if ("error".equals(status)) {
            return TargetsResponse.builder()
                    .status(status)
                    .error(response.path("error").asText())
                    .errorType(response.path("errorType").asText())
                    .build();
        }

        JsonNode dataNode = response.path("data");
        List<TargetsResponse.ActiveTarget> activeTargets = new ArrayList<>();
        List<TargetsResponse.DroppedTarget> droppedTargets = new ArrayList<>();

        JsonNode activeNode = dataNode.path("activeTargets");
        if (activeNode.isArray()) {
            for (JsonNode node : activeNode) {
                TargetsResponse.ActiveTarget target = TargetsResponse.ActiveTarget.builder()
                        .discoveredLabels(parseLabelsMap(node.path("discoveredLabels")))
                        .labels(parseLabelsMap(node.path("labels")))
                        .scrapePool(node.path("scrapePool").asText())
                        .scrapeUrl(node.path("scrapeUrl").asText())
                        .globalUrl(node.path("globalUrl").asText())
                        .lastError(node.path("lastError").asText())
                        .lastScrape(node.path("lastScrape").asText())
                        .lastScrapeDuration(node.path("lastScrapeDuration").asDouble())
                        .health(node.path("health").asText())
                        .build();
                activeTargets.add(target);
            }
        }

        JsonNode droppedNode = dataNode.path("droppedTargets");
        if (droppedNode.isArray()) {
            for (JsonNode node : droppedNode) {
                TargetsResponse.DroppedTarget target = TargetsResponse.DroppedTarget.builder()
                        .discoveredLabels(parseLabelsMap(node.path("discoveredLabels")))
                        .build();
                droppedTargets.add(target);
            }
        }

        return TargetsResponse.builder()
                .status(status)
                .data(TargetsResponse.TargetsData.builder()
                        .activeTargets(activeTargets)
                        .droppedTargets(droppedTargets)
                        .build())
                .build();
    }

    private Map<String, String> parseLabelsMap(JsonNode node) {
        Map<String, String> labels = new HashMap<>();
        if (node != null && !node.isMissingNode()) {
            node.fields().forEachRemaining(entry ->
                    labels.put(entry.getKey(), entry.getValue().asText()));
        }
        return labels;
    }
}
