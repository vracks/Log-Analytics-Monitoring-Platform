package com.lamp.alert.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lamp.alert.config.KafkaConfig;
import com.lamp.alert.dto.AlertEvent;
import com.lamp.alert.dto.AlertInstanceDto;
import com.lamp.alert.dto.AlertStatsDto;
import com.lamp.alert.model.AlertInstance;
import com.lamp.alert.model.AlertRule;
import com.lamp.alert.repository.AlertInstanceRepository;
import com.lamp.alert.repository.AlertRuleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AlertInstanceService {

    private final AlertInstanceRepository alertInstanceRepository;
    private final AlertRuleRepository alertRuleRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public List<AlertInstanceDto> getAllInstances() {
        return alertInstanceRepository.findAllByOrderByTriggeredAtDesc().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public List<AlertInstanceDto> getByStatus(String status) {
        return alertInstanceRepository.findByStatusOrderByTriggeredAtDesc(status).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public List<AlertInstanceDto> getByStatuses(List<String> statuses) {
        return alertInstanceRepository.findByStatusInOrderByTriggeredAtDesc(statuses).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public List<AlertInstanceDto> getByRuleId(UUID ruleId) {
        return alertInstanceRepository.findByRuleIdOrderByTriggeredAtDesc(ruleId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public List<AlertInstanceDto> getByTimeRange(Instant start, Instant end) {
        return alertInstanceRepository.findByTriggeredAtBetweenOrderByTriggeredAtDesc(start, end).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public Optional<AlertInstanceDto> getById(UUID id) {
        return alertInstanceRepository.findById(id).map(this::toDto);
    }

    @Transactional
    public AlertInstanceDto acknowledge(UUID id, UUID userId) {
        AlertInstance instance = alertInstanceRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Alert instance not found: " + id));

        instance.setStatus("acknowledged");
        instance.setAcknowledgedAt(Instant.now());
        instance.setAcknowledgedBy(userId);

        AlertInstance saved = alertInstanceRepository.save(instance);
        log.info("Alert instance {} acknowledged by user {}", id, userId);

        publishAlertEvent(saved, "acknowledged");
        return toDto(saved);
    }

    @Transactional
    public AlertInstanceDto resolve(UUID id, UUID userId) {
        AlertInstance instance = alertInstanceRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Alert instance not found: " + id));

        instance.setStatus("resolved");
        instance.setResolvedAt(Instant.now());

        AlertInstance saved = alertInstanceRepository.save(instance);
        log.info("Alert instance {} resolved by user {}", id, userId);

        publishAlertEvent(saved, "resolved");
        return toDto(saved);
    }

    @Transactional
    public AlertInstanceDto silence(UUID id) {
        AlertInstance instance = alertInstanceRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Alert instance not found: " + id));

        instance.setStatus("silenced");

        AlertInstance saved = alertInstanceRepository.save(instance);
        log.info("Alert instance {} silenced", id);
        return toDto(saved);
    }

    public AlertStatsDto getStats() {
        return AlertStatsDto.builder()
                .firingCount(alertInstanceRepository.countByStatus("firing"))
                .resolvedCount(alertInstanceRepository.countByStatus("resolved"))
                .silencedCount(alertInstanceRepository.countByStatus("silenced"))
                .acknowledgedCount(alertInstanceRepository.countByStatus("acknowledged"))
                .totalRules(alertRuleRepository.count())
                .enabledRules(alertRuleRepository.findByEnabledTrueOrderByCreatedAtDesc().size())
                .build();
    }

    private void publishAlertEvent(AlertInstance instance, String eventType) {
        try {
            Optional<AlertRule> rule = alertRuleRepository.findById(instance.getRuleId());
            AlertEvent event = AlertEvent.builder()
                    .alertInstanceId(instance.getId())
                    .ruleId(instance.getRuleId())
                    .ruleName(rule.map(AlertRule::getName).orElse("Unknown"))
                    .status(eventType)
                    .severity(instance.getSeverity())
                    .value(instance.getValue())
                    .labels(instance.getLabels())
                    .annotations(instance.getAnnotations())
                    .notificationChannels(rule.map(AlertRule::getNotificationChannels).orElse(new UUID[0]))
                    .triggeredAt(instance.getTriggeredAt())
                    .resolvedAt(instance.getResolvedAt())
                    .build();

            String json = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(KafkaConfig.ALERT_EVENTS_TOPIC, instance.getId().toString(), json);
            log.debug("Published alert event for instance: {}", instance.getId());
        } catch (Exception e) {
            log.error("Failed to publish alert event for instance: {}", instance.getId(), e);
        }
    }

    private AlertInstanceDto toDto(AlertInstance entity) {
        String ruleName = null;
        if (entity.getRuleId() != null) {
            ruleName = alertRuleRepository.findById(entity.getRuleId())
                    .map(AlertRule::getName)
                    .orElse(null);
        }

        return AlertInstanceDto.builder()
                .id(entity.getId())
                .ruleId(entity.getRuleId())
                .fingerprint(entity.getFingerprint())
                .status(entity.getStatus())
                .severity(entity.getSeverity())
                .triggeredAt(entity.getTriggeredAt())
                .resolvedAt(entity.getResolvedAt())
                .acknowledgedAt(entity.getAcknowledgedAt())
                .acknowledgedBy(entity.getAcknowledgedBy())
                .value(entity.getValue())
                .labels(entity.getLabels())
                .annotations(entity.getAnnotations())
                .createdAt(entity.getCreatedAt())
                .ruleName(ruleName)
                .build();
    }
}
