package com.lamp.common.util;

import java.time.*;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Optional;

/**
 * Utility class for date and time operations.
 */
public final class DateUtils {

    public static final String ISO_DATETIME_FORMAT = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'";
    public static final String ISO_DATE_FORMAT = "yyyy-MM-dd";
    public static final DateTimeFormatter ISO_DATETIME_FORMATTER =
            DateTimeFormatter.ofPattern(ISO_DATETIME_FORMAT).withZone(ZoneOffset.UTC);
    public static final DateTimeFormatter ISO_DATE_FORMATTER =
            DateTimeFormatter.ofPattern(ISO_DATE_FORMAT);

    private DateUtils() {
        // Utility class
    }

    /**
     * Get the current UTC instant.
     */
    public static Instant now() {
        return Instant.now();
    }

    /**
     * Get the current UTC date-time.
     */
    public static ZonedDateTime nowUtc() {
        return ZonedDateTime.now(ZoneOffset.UTC);
    }

    /**
     * Format an instant to ISO 8601 string.
     */
    public static String formatIso(Instant instant) {
        return ISO_DATETIME_FORMATTER.format(instant);
    }

    /**
     * Format a ZonedDateTime to ISO 8601 string.
     */
    public static String formatIso(ZonedDateTime dateTime) {
        return ISO_DATETIME_FORMATTER.format(dateTime);
    }

    /**
     * Parse an ISO 8601 string to Instant.
     */
    public static Optional<Instant> parseIso(String dateTimeString) {
        if (dateTimeString == null || dateTimeString.isEmpty()) {
            return Optional.empty();
        }
        try {
            return Optional.of(Instant.parse(dateTimeString));
        } catch (DateTimeParseException e) {
            try {
                return Optional.of(ZonedDateTime.parse(dateTimeString).toInstant());
            } catch (DateTimeParseException e2) {
                return Optional.empty();
            }
        }
    }

    /**
     * Parse a relative time expression (e.g., "now-1h", "now-7d").
     */
    public static Instant parseRelativeTime(String expression) {
        if (expression == null || expression.isEmpty()) {
            return now();
        }

        expression = expression.trim().toLowerCase();

        if ("now".equals(expression)) {
            return now();
        }

        if (expression.startsWith("now-")) {
            String duration = expression.substring(4);
            Duration offset = parseDuration(duration);
            return now().minus(offset);
        }

        if (expression.startsWith("now+")) {
            String duration = expression.substring(4);
            Duration offset = parseDuration(duration);
            return now().plus(offset);
        }

        // Try to parse as ISO string
        return parseIso(expression).orElse(now());
    }

    /**
     * Parse a duration string (e.g., "1h", "30m", "7d").
     */
    public static Duration parseDuration(String durationString) {
        if (durationString == null || durationString.isEmpty()) {
            return Duration.ZERO;
        }

        durationString = durationString.trim().toLowerCase();
        char unit = durationString.charAt(durationString.length() - 1);
        long value;

        try {
            value = Long.parseLong(durationString.substring(0, durationString.length() - 1));
        } catch (NumberFormatException e) {
            return Duration.ZERO;
        }

        return switch (unit) {
            case 's' -> Duration.ofSeconds(value);
            case 'm' -> Duration.ofMinutes(value);
            case 'h' -> Duration.ofHours(value);
            case 'd' -> Duration.ofDays(value);
            case 'w' -> Duration.ofDays(value * 7);
            default -> Duration.ZERO;
        };
    }

    /**
     * Format a duration to human-readable string.
     */
    public static String formatDuration(Duration duration) {
        if (duration == null || duration.isZero()) {
            return "0s";
        }

        long seconds = duration.getSeconds();
        long absSeconds = Math.abs(seconds);

        if (absSeconds < 60) {
            return seconds + "s";
        } else if (absSeconds < 3600) {
            return (seconds / 60) + "m";
        } else if (absSeconds < 86400) {
            return (seconds / 3600) + "h";
        } else {
            return (seconds / 86400) + "d";
        }
    }

    /**
     * Get the start of the day for a given instant.
     */
    public static Instant startOfDay(Instant instant) {
        return instant.atZone(ZoneOffset.UTC)
                .toLocalDate()
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant();
    }

    /**
     * Get the end of the day for a given instant.
     */
    public static Instant endOfDay(Instant instant) {
        return instant.atZone(ZoneOffset.UTC)
                .toLocalDate()
                .plusDays(1)
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant()
                .minusNanos(1);
    }
}
