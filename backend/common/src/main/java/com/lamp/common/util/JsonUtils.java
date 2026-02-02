package com.lamp.common.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.Optional;

/**
 * Utility class for JSON operations.
 */
@Slf4j
public final class JsonUtils {

    private static final ObjectMapper OBJECT_MAPPER;

    static {
        OBJECT_MAPPER = new ObjectMapper();
        OBJECT_MAPPER.registerModule(new JavaTimeModule());
        OBJECT_MAPPER.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        OBJECT_MAPPER.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
    }

    private JsonUtils() {
        // Utility class
    }

    /**
     * Get the shared ObjectMapper instance.
     */
    public static ObjectMapper getObjectMapper() {
        return OBJECT_MAPPER;
    }

    /**
     * Convert object to JSON string.
     */
    public static Optional<String> toJson(Object object) {
        if (object == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(OBJECT_MAPPER.writeValueAsString(object));
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize object to JSON", e);
            return Optional.empty();
        }
    }

    /**
     * Convert object to JSON string, throwing exception on failure.
     */
    public static String toJsonOrThrow(Object object) {
        try {
            return OBJECT_MAPPER.writeValueAsString(object);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize object to JSON", e);
        }
    }

    /**
     * Convert object to pretty-printed JSON string.
     */
    public static Optional<String> toPrettyJson(Object object) {
        if (object == null) {
            return Optional.empty();
        }
        try {
            return Optional.of(OBJECT_MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(object));
        } catch (JsonProcessingException e) {
            log.error("Failed to serialize object to JSON", e);
            return Optional.empty();
        }
    }

    /**
     * Parse JSON string to object.
     */
    public static <T> Optional<T> fromJson(String json, Class<T> clazz) {
        if (json == null || json.isEmpty()) {
            return Optional.empty();
        }
        try {
            return Optional.of(OBJECT_MAPPER.readValue(json, clazz));
        } catch (JsonProcessingException e) {
            log.error("Failed to deserialize JSON to object", e);
            return Optional.empty();
        }
    }

    /**
     * Parse JSON string to object using TypeReference for generics.
     */
    public static <T> Optional<T> fromJson(String json, TypeReference<T> typeReference) {
        if (json == null || json.isEmpty()) {
            return Optional.empty();
        }
        try {
            return Optional.of(OBJECT_MAPPER.readValue(json, typeReference));
        } catch (JsonProcessingException e) {
            log.error("Failed to deserialize JSON to object", e);
            return Optional.empty();
        }
    }

    /**
     * Parse JSON string to JsonNode.
     */
    public static Optional<JsonNode> parseJson(String json) {
        if (json == null || json.isEmpty()) {
            return Optional.empty();
        }
        try {
            return Optional.of(OBJECT_MAPPER.readTree(json));
        } catch (JsonProcessingException e) {
            log.error("Failed to parse JSON", e);
            return Optional.empty();
        }
    }

    /**
     * Convert object to Map.
     */
    @SuppressWarnings("unchecked")
    public static Map<String, Object> toMap(Object object) {
        return OBJECT_MAPPER.convertValue(object, Map.class);
    }

    /**
     * Convert Map to object.
     */
    public static <T> T fromMap(Map<String, Object> map, Class<T> clazz) {
        return OBJECT_MAPPER.convertValue(map, clazz);
    }

    /**
     * Deep clone an object via JSON serialization.
     */
    public static <T> T deepClone(T object, Class<T> clazz) {
        return toJson(object)
                .flatMap(json -> fromJson(json, clazz))
                .orElse(null);
    }

    /**
     * Check if string is valid JSON.
     */
    public static boolean isValidJson(String json) {
        if (json == null || json.isEmpty()) {
            return false;
        }
        try {
            OBJECT_MAPPER.readTree(json);
            return true;
        } catch (JsonProcessingException e) {
            return false;
        }
    }
}
