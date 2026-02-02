package com.lamp.notification.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lamp.notification.dto.AlertEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AlertEventConsumer {

    private final NotificationDispatchService dispatchService;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "alert-events", groupId = "notification-service")
    public void consumeAlertEvent(String message) {
        try {
            AlertEvent event = objectMapper.readValue(message, AlertEvent.class);
            log.info("Received alert event: instanceId={} rule={} status={}",
                    event.getAlertInstanceId(), event.getRuleName(), event.getStatus());
            dispatchService.dispatchAlert(event);
        } catch (Exception e) {
            log.error("Failed to process alert event: {}", message, e);
        }
    }
}
