package com.lamp.ingestion.service;

import com.lamp.ingestion.dto.LogIngestionRequest;
import com.lamp.ingestion.parser.LogParser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Slf4j
@Service
public class LogParserService {

    private final List<LogParser> parsers;

    public LogParserService(List<LogParser> parsers) {
        this.parsers = parsers;
        log.info("Initialized LogParserService with {} parsers: {}",
                parsers.size(),
                parsers.stream().map(LogParser::getFormat).toList());
    }

    public LogIngestionRequest parse(String rawLog, String defaultService, String defaultHost) {
        // Try each parser
        for (LogParser parser : parsers) {
            if (parser.canParse(rawLog)) {
                Optional<LogIngestionRequest> result = parser.parse(rawLog);
                if (result.isPresent()) {
                    LogIngestionRequest request = result.get();

                    // Apply defaults if not parsed
                    if (request.getService() == null) {
                        request.setService(defaultService);
                    }
                    if (request.getHost() == null) {
                        request.setHost(defaultHost);
                    }
                    if (request.getSource() == null) {
                        request.setSource(parser.getFormat());
                    }

                    log.debug("Parsed log using {} parser", parser.getFormat());
                    return request;
                }
            }
        }

        // Fallback: treat as plain text message
        log.debug("No parser matched, treating as plain text");
        return LogIngestionRequest.builder()
                .timestamp(Instant.now())
                .message(rawLog)
                .level("INFO")
                .service(defaultService)
                .host(defaultHost)
                .source("raw")
                .build();
    }
}
