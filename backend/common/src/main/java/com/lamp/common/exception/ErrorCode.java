package com.lamp.common.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

/**
 * Enumeration of all error codes used across the platform.
 */
@Getter
@RequiredArgsConstructor
public enum ErrorCode {

    // Authentication errors (1xxx)
    INVALID_CREDENTIALS("AUTH_1001", "Invalid email or password", HttpStatus.UNAUTHORIZED),
    TOKEN_EXPIRED("AUTH_1002", "Token has expired", HttpStatus.UNAUTHORIZED),
    TOKEN_INVALID("AUTH_1003", "Invalid token", HttpStatus.UNAUTHORIZED),
    REFRESH_TOKEN_EXPIRED("AUTH_1004", "Refresh token has expired", HttpStatus.UNAUTHORIZED),
    REFRESH_TOKEN_INVALID("AUTH_1005", "Invalid refresh token", HttpStatus.UNAUTHORIZED),
    ACCOUNT_LOCKED("AUTH_1006", "Account is locked", HttpStatus.FORBIDDEN),
    ACCOUNT_DISABLED("AUTH_1007", "Account is disabled", HttpStatus.FORBIDDEN),
    EMAIL_NOT_VERIFIED("AUTH_1008", "Email not verified", HttpStatus.FORBIDDEN),

    // Authorization errors (2xxx)
    ACCESS_DENIED("AUTHZ_2001", "Access denied", HttpStatus.FORBIDDEN),
    INSUFFICIENT_PERMISSIONS("AUTHZ_2002", "Insufficient permissions", HttpStatus.FORBIDDEN),
    INVALID_API_KEY("AUTHZ_2003", "Invalid API key", HttpStatus.UNAUTHORIZED),
    API_KEY_EXPIRED("AUTHZ_2004", "API key has expired", HttpStatus.UNAUTHORIZED),

    // Validation errors (3xxx)
    VALIDATION_ERROR("VAL_3001", "Validation error", HttpStatus.BAD_REQUEST),
    INVALID_REQUEST("VAL_3002", "Invalid request", HttpStatus.BAD_REQUEST),
    MISSING_REQUIRED_FIELD("VAL_3003", "Missing required field", HttpStatus.BAD_REQUEST),
    INVALID_FORMAT("VAL_3004", "Invalid format", HttpStatus.BAD_REQUEST),

    // Resource errors (4xxx)
    RESOURCE_NOT_FOUND("RES_4001", "Resource not found", HttpStatus.NOT_FOUND),
    USER_NOT_FOUND("RES_4002", "User not found", HttpStatus.NOT_FOUND),
    DASHBOARD_NOT_FOUND("RES_4003", "Dashboard not found", HttpStatus.NOT_FOUND),
    ALERT_RULE_NOT_FOUND("RES_4004", "Alert rule not found", HttpStatus.NOT_FOUND),
    SAVED_SEARCH_NOT_FOUND("RES_4005", "Saved search not found", HttpStatus.NOT_FOUND),
    NOTIFICATION_CHANNEL_NOT_FOUND("RES_4006", "Notification channel not found", HttpStatus.NOT_FOUND),

    // Conflict errors (5xxx)
    RESOURCE_ALREADY_EXISTS("CONF_5001", "Resource already exists", HttpStatus.CONFLICT),
    EMAIL_ALREADY_EXISTS("CONF_5002", "Email already exists", HttpStatus.CONFLICT),
    DUPLICATE_NAME("CONF_5003", "Name already exists", HttpStatus.CONFLICT),

    // Rate limiting (6xxx)
    RATE_LIMIT_EXCEEDED("RATE_6001", "Rate limit exceeded", HttpStatus.TOO_MANY_REQUESTS),

    // External service errors (7xxx)
    OPENSEARCH_ERROR("EXT_7001", "OpenSearch error", HttpStatus.SERVICE_UNAVAILABLE),
    PROMETHEUS_ERROR("EXT_7002", "Prometheus error", HttpStatus.SERVICE_UNAVAILABLE),
    JAEGER_ERROR("EXT_7003", "Jaeger error", HttpStatus.SERVICE_UNAVAILABLE),
    KAFKA_ERROR("EXT_7004", "Kafka error", HttpStatus.SERVICE_UNAVAILABLE),
    NOTIFICATION_DELIVERY_ERROR("EXT_7005", "Failed to deliver notification", HttpStatus.SERVICE_UNAVAILABLE),

    // Internal errors (9xxx)
    INTERNAL_ERROR("INT_9001", "Internal server error", HttpStatus.INTERNAL_SERVER_ERROR),
    SERVICE_UNAVAILABLE("INT_9002", "Service temporarily unavailable", HttpStatus.SERVICE_UNAVAILABLE);

    private final String code;
    private final String defaultMessage;
    private final HttpStatus httpStatus;
}
