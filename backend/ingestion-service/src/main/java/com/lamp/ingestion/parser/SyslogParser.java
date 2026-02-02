package com.lamp.ingestion.parser;

import com.lamp.ingestion.dto.LogIngestionRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Component
public class SyslogParser implements LogParser {

    // RFC 3164 format: <priority>timestamp hostname program[pid]: message
    private static final Pattern RFC3164_PATTERN = Pattern.compile(
            "^<(\\d+)>([A-Z][a-z]{2}\\s+\\d{1,2}\\s+\\d{2}:\\d{2}:\\d{2})\\s+(\\S+)\\s+(\\S+?)(?:\\[(\\d+)\\])?:\\s*(.*)$"
    );

    // RFC 5424 format: <priority>version timestamp hostname app-name procid msgid structured-data msg
    private static final Pattern RFC5424_PATTERN = Pattern.compile(
            "^<(\\d+)>(\\d+)\\s+(\\S+)\\s+(\\S+)\\s+(\\S+)\\s+(\\S+)\\s+(\\S+)\\s+(\\S+)\\s*(.*)$"
    );

    private static final DateTimeFormatter RFC3164_DATE_FORMAT = DateTimeFormatter
            .ofPattern("MMM d HH:mm:ss", Locale.ENGLISH);

    @Override
    public Optional<LogIngestionRequest> parse(String rawLog) {
        // Try RFC 5424 first
        Matcher rfc5424 = RFC5424_PATTERN.matcher(rawLog);
        if (rfc5424.matches()) {
            return parseRfc5424(rfc5424);
        }

        // Try RFC 3164
        Matcher rfc3164 = RFC3164_PATTERN.matcher(rawLog);
        if (rfc3164.matches()) {
            return parseRfc3164(rfc3164);
        }

        return Optional.empty();
    }

    private Optional<LogIngestionRequest> parseRfc3164(Matcher matcher) {
        try {
            int priority = Integer.parseInt(matcher.group(1));
            String timestampStr = matcher.group(2);
            String hostname = matcher.group(3);
            String program = matcher.group(4);
            String pid = matcher.group(5);
            String message = matcher.group(6);

            // Parse timestamp (assumes current year)
            LocalDateTime localDateTime = LocalDateTime.parse(
                    timestampStr,
                    RFC3164_DATE_FORMAT.withLocale(Locale.ENGLISH)
            ).withYear(LocalDateTime.now().getYear());
            Instant timestamp = localDateTime.toInstant(ZoneOffset.UTC);

            String level = priorityToLevel(priority);

            return Optional.of(LogIngestionRequest.builder()
                    .timestamp(timestamp)
                    .message(message)
                    .level(level)
                    .service(program)
                    .host(hostname)
                    .source("syslog")
                    .thread(pid)
                    .build());
        } catch (Exception e) {
            log.debug("Failed to parse RFC 3164 syslog: {}", e.getMessage());
            return Optional.empty();
        }
    }

    private Optional<LogIngestionRequest> parseRfc5424(Matcher matcher) {
        try {
            int priority = Integer.parseInt(matcher.group(1));
            int version = Integer.parseInt(matcher.group(2));
            String timestampStr = matcher.group(3);
            String hostname = matcher.group(4);
            String appName = matcher.group(5);
            String procId = matcher.group(6);
            String msgId = matcher.group(7);
            String structuredData = matcher.group(8);
            String message = matcher.group(9);

            Instant timestamp;
            if ("-".equals(timestampStr)) {
                timestamp = Instant.now();
            } else {
                try {
                    timestamp = Instant.parse(timestampStr);
                } catch (DateTimeParseException e) {
                    timestamp = Instant.now();
                }
            }

            String level = priorityToLevel(priority);

            return Optional.of(LogIngestionRequest.builder()
                    .timestamp(timestamp)
                    .message(message)
                    .level(level)
                    .service("-".equals(appName) ? null : appName)
                    .host("-".equals(hostname) ? null : hostname)
                    .source("syslog")
                    .thread("-".equals(procId) ? null : procId)
                    .build());
        } catch (Exception e) {
            log.debug("Failed to parse RFC 5424 syslog: {}", e.getMessage());
            return Optional.empty();
        }
    }

    @Override
    public boolean canParse(String rawLog) {
        if (rawLog == null || rawLog.isBlank()) {
            return false;
        }
        return rawLog.startsWith("<") && (RFC3164_PATTERN.matcher(rawLog).matches() || RFC5424_PATTERN.matcher(rawLog).matches());
    }

    @Override
    public String getFormat() {
        return "syslog";
    }

    private String priorityToLevel(int priority) {
        int severity = priority % 8;
        return switch (severity) {
            case 0, 1, 2 -> "FATAL";
            case 3 -> "ERROR";
            case 4 -> "WARN";
            case 5, 6 -> "INFO";
            case 7 -> "DEBUG";
            default -> "INFO";
        };
    }
}
