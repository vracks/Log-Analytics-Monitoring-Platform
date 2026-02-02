package com.lamp.log.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lamp.log.dto.LogSearchRequest;
import com.lamp.log.dto.LogSearchResponse;
import com.lamp.log.model.LogEntry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.opensearch.client.opensearch.OpenSearchClient;
import org.opensearch.client.opensearch._types.FieldValue;
import org.opensearch.client.opensearch._types.SortOrder;
import org.opensearch.client.opensearch._types.aggregations.Aggregation;
import org.opensearch.client.opensearch._types.aggregations.DateHistogramBucket;
import org.opensearch.client.opensearch._types.aggregations.StringTermsBucket;
import org.opensearch.client.opensearch._types.query_dsl.BoolQuery;
import org.opensearch.client.opensearch._types.query_dsl.Query;
import org.opensearch.client.opensearch._types.query_dsl.RangeQuery;
import org.opensearch.client.opensearch.core.SearchRequest;
import org.opensearch.client.opensearch.core.SearchResponse;
import org.opensearch.client.opensearch.core.search.Hit;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class LogSearchService {

    private final OpenSearchClient openSearchClient;
    private final ObjectMapper objectMapper;

    @Value("${opensearch.index.logs-pattern}")
    private String logsIndexPattern;

    public LogSearchResponse search(LogSearchRequest request) {
        try {
            // Build the query
            BoolQuery.Builder boolQuery = new BoolQuery.Builder();

            // Full-text search
            if (request.getQuery() != null && !request.getQuery().isBlank()) {
                boolQuery.must(Query.of(q -> q
                        .queryString(qs -> qs
                                .query(request.getQuery())
                                .defaultField("message")
                                .analyzeWildcard(true))));
            }

            // Time range filter
            Instant startTime = request.getStartTime() != null ? request.getStartTime() : Instant.now().minus(1, ChronoUnit.HOURS);
            Instant endTime = request.getEndTime() != null ? request.getEndTime() : Instant.now();

            boolQuery.filter(Query.of(q -> q
                    .range(RangeQuery.of(r -> r
                            .field("timestamp")
                            .gte(org.opensearch.client.json.JsonData.of(startTime.toString()))
                            .lte(org.opensearch.client.json.JsonData.of(endTime.toString()))))));

            // Level filter
            if (request.getLevels() != null && !request.getLevels().isEmpty()) {
                List<FieldValue> levelValues = request.getLevels().stream()
                        .map(l -> FieldValue.of(l.name()))
                        .collect(Collectors.toList());
                boolQuery.filter(Query.of(q -> q
                        .terms(t -> t
                                .field("level")
                                .terms(tv -> tv.value(levelValues)))));
            }

            // Service filter
            if (request.getServices() != null && !request.getServices().isEmpty()) {
                List<FieldValue> serviceValues = request.getServices().stream()
                        .map(FieldValue::of)
                        .collect(Collectors.toList());
                boolQuery.filter(Query.of(q -> q
                        .terms(t -> t
                                .field("service")
                                .terms(tv -> tv.value(serviceValues)))));
            }

            // Host filter
            if (request.getHosts() != null && !request.getHosts().isEmpty()) {
                List<FieldValue> hostValues = request.getHosts().stream()
                        .map(FieldValue::of)
                        .collect(Collectors.toList());
                boolQuery.filter(Query.of(q -> q
                        .terms(t -> t
                                .field("host")
                                .terms(tv -> tv.value(hostValues)))));
            }

            // Trace ID filter
            if (request.getTraceId() != null && !request.getTraceId().isBlank()) {
                boolQuery.filter(Query.of(q -> q
                        .term(t -> t
                                .field("traceId")
                                .value(FieldValue.of(request.getTraceId())))));
            }

            // Calculate histogram interval based on time range
            long durationMinutes = ChronoUnit.MINUTES.between(startTime, endTime);
            String histogramInterval = calculateHistogramInterval(durationMinutes);

            // Build search request with aggregations
            SearchRequest searchRequest = SearchRequest.of(s -> s
                    .index(logsIndexPattern)
                    .query(Query.of(q -> q.bool(boolQuery.build())))
                    .from(request.getPage() * request.getSize())
                    .size(request.getSize())
                    .sort(sort -> sort
                            .field(f -> f
                                    .field(request.getSortField())
                                    .order(request.getSortOrder() == LogSearchRequest.SortOrder.ASC
                                            ? SortOrder.Asc : SortOrder.Desc)))
                    .aggregations("level_counts", Aggregation.of(a -> a
                            .terms(t -> t.field("level").size(10))))
                    .aggregations("service_counts", Aggregation.of(a -> a
                            .terms(t -> t.field("service").size(50))))
                    .aggregations("histogram", Aggregation.of(a -> a
                            .dateHistogram(dh -> dh
                                    .field("timestamp")
                                    .fixedInterval(fi -> fi.time(histogramInterval))))));

            // Execute search
            SearchResponse<LogEntry> response = openSearchClient.search(searchRequest, LogEntry.class);

            // Parse results
            List<LogEntry> logs = response.hits().hits().stream()
                    .map(Hit::source)
                    .filter(Objects::nonNull)
                    .collect(Collectors.toList());

            // Set IDs from hits
            for (int i = 0; i < logs.size() && i < response.hits().hits().size(); i++) {
                logs.get(i).setId(response.hits().hits().get(i).id());
            }

            long total = response.hits().total() != null ? response.hits().total().value() : 0;

            // Parse aggregations
            Map<String, Long> levelCounts = new HashMap<>();
            if (response.aggregations() != null && response.aggregations().get("level_counts") != null) {
                List<StringTermsBucket> levelBuckets = response.aggregations()
                        .get("level_counts").sterms().buckets().array();
                for (StringTermsBucket bucket : levelBuckets) {
                    levelCounts.put(bucket.key(), bucket.docCount());
                }
            }

            Map<String, Long> serviceCounts = new HashMap<>();
            if (response.aggregations() != null && response.aggregations().get("service_counts") != null) {
                List<StringTermsBucket> serviceBuckets = response.aggregations()
                        .get("service_counts").sterms().buckets().array();
                for (StringTermsBucket bucket : serviceBuckets) {
                    serviceCounts.put(bucket.key(), bucket.docCount());
                }
            }

            List<LogSearchResponse.HistogramBucket> histogram = new ArrayList<>();
            if (response.aggregations() != null && response.aggregations().get("histogram") != null) {
                List<DateHistogramBucket> histogramBuckets = response.aggregations()
                        .get("histogram").dateHistogram().buckets().array();
                for (DateHistogramBucket bucket : histogramBuckets) {
                    histogram.add(LogSearchResponse.HistogramBucket.builder()
                            .timestamp(Long.parseLong(bucket.key()))
                            .count(bucket.docCount())
                            .build());
                }
            }

            return LogSearchResponse.builder()
                    .logs(logs)
                    .total(total)
                    .page(request.getPage())
                    .size(request.getSize())
                    .totalPages((int) Math.ceil((double) total / request.getSize()))
                    .levelCounts(levelCounts)
                    .serviceCounts(serviceCounts)
                    .histogram(histogram)
                    .build();

        } catch (IOException e) {
            log.error("Failed to search logs", e);
            throw new RuntimeException("Failed to search logs", e);
        }
    }

    public Optional<LogEntry> getById(String id) {
        try {
            var response = openSearchClient.get(g -> g
                    .index(logsIndexPattern)
                    .id(id), LogEntry.class);

            if (response.found() && response.source() != null) {
                LogEntry entry = response.source();
                entry.setId(id);
                return Optional.of(entry);
            }
            return Optional.empty();
        } catch (IOException e) {
            log.error("Failed to get log by id: {}", id, e);
            throw new RuntimeException("Failed to get log", e);
        }
    }

    private String calculateHistogramInterval(long durationMinutes) {
        if (durationMinutes <= 60) {
            return "1m";
        } else if (durationMinutes <= 360) {
            return "5m";
        } else if (durationMinutes <= 1440) {
            return "15m";
        } else if (durationMinutes <= 10080) {
            return "1h";
        } else {
            return "1d";
        }
    }
}
