package com.lamp.alert.service;

import com.lamp.alert.dto.AlertRuleCreateRequest;
import com.lamp.alert.dto.AlertRuleDto;
import com.lamp.alert.dto.AlertRuleUpdateRequest;
import com.lamp.alert.model.AlertRule;
import com.lamp.alert.repository.AlertInstanceRepository;
import com.lamp.alert.repository.AlertRuleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AlertRuleService {

    private final AlertRuleRepository alertRuleRepository;
    private final AlertInstanceRepository alertInstanceRepository;

    public List<AlertRuleDto> getAllRules() {
        return alertRuleRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public List<AlertRuleDto> getRulesBySource(String source) {
        return alertRuleRepository.findBySourceOrderByCreatedAtDesc(source).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public List<AlertRuleDto> getRulesBySeverity(String severity) {
        return alertRuleRepository.findBySeverityOrderByCreatedAtDesc(severity).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public Optional<AlertRuleDto> getById(UUID id) {
        return alertRuleRepository.findById(id).map(this::toDto);
    }

    @Transactional
    public AlertRuleDto create(AlertRuleCreateRequest request, UUID userId) {
        AlertRule rule = AlertRule.builder()
                .name(request.getName())
                .description(request.getDescription())
                .type(request.getType())
                .source(request.getSource())
                .query(request.getQuery())
                .condition(request.getCondition())
                .severity(request.getSeverity())
                .notificationChannels(request.getNotificationChannels() != null ? request.getNotificationChannels() : new UUID[0])
                .labels(request.getLabels() != null ? request.getLabels() : Map.of())
                .annotations(request.getAnnotations() != null ? request.getAnnotations() : Map.of())
                .enabled(request.getEnabled() != null ? request.getEnabled() : true)
                .cooldownMinutes(request.getCooldownMinutes() != null ? request.getCooldownMinutes() : 5)
                .evaluationIntervalSeconds(request.getEvaluationIntervalSeconds() != null ? request.getEvaluationIntervalSeconds() : 60)
                .forDurationSeconds(request.getForDurationSeconds() != null ? request.getForDurationSeconds() : 0)
                .createdBy(userId)
                .build();

        AlertRule saved = alertRuleRepository.save(rule);
        log.info("Created alert rule: {} for user: {}", saved.getId(), userId);
        return toDto(saved);
    }

    @Transactional
    public Optional<AlertRuleDto> update(UUID id, AlertRuleUpdateRequest request, UUID userId) {
        return alertRuleRepository.findById(id)
                .map(rule -> {
                    if (request.getName() != null) rule.setName(request.getName());
                    if (request.getDescription() != null) rule.setDescription(request.getDescription());
                    if (request.getType() != null) rule.setType(request.getType());
                    if (request.getSource() != null) rule.setSource(request.getSource());
                    if (request.getQuery() != null) rule.setQuery(request.getQuery());
                    if (request.getCondition() != null) rule.setCondition(request.getCondition());
                    if (request.getSeverity() != null) rule.setSeverity(request.getSeverity());
                    if (request.getNotificationChannels() != null) rule.setNotificationChannels(request.getNotificationChannels());
                    if (request.getLabels() != null) rule.setLabels(request.getLabels());
                    if (request.getAnnotations() != null) rule.setAnnotations(request.getAnnotations());
                    if (request.getEnabled() != null) rule.setEnabled(request.getEnabled());
                    if (request.getCooldownMinutes() != null) rule.setCooldownMinutes(request.getCooldownMinutes());
                    if (request.getEvaluationIntervalSeconds() != null) rule.setEvaluationIntervalSeconds(request.getEvaluationIntervalSeconds());
                    if (request.getForDurationSeconds() != null) rule.setForDurationSeconds(request.getForDurationSeconds());

                    AlertRule saved = alertRuleRepository.save(rule);
                    log.info("Updated alert rule: {} by user: {}", id, userId);
                    return toDto(saved);
                });
    }

    @Transactional
    public boolean delete(UUID id, UUID userId) {
        return alertRuleRepository.findById(id)
                .map(rule -> {
                    alertRuleRepository.delete(rule);
                    log.info("Deleted alert rule: {} by user: {}", id, userId);
                    return true;
                })
                .orElse(false);
    }

    @Transactional
    public Optional<AlertRuleDto> toggleEnabled(UUID id, UUID userId) {
        return alertRuleRepository.findById(id)
                .map(rule -> {
                    rule.setEnabled(!rule.isEnabled());
                    AlertRule saved = alertRuleRepository.save(rule);
                    log.info("Toggled alert rule: {} enabled={} by user: {}", id, saved.isEnabled(), userId);
                    return toDto(saved);
                });
    }

    private AlertRuleDto toDto(AlertRule entity) {
        long firingCount = alertInstanceRepository.countByStatus("firing");
        return AlertRuleDto.builder()
                .id(entity.getId())
                .name(entity.getName())
                .description(entity.getDescription())
                .type(entity.getType())
                .source(entity.getSource())
                .query(entity.getQuery())
                .condition(entity.getCondition())
                .severity(entity.getSeverity())
                .notificationChannels(entity.getNotificationChannels())
                .labels(entity.getLabels())
                .annotations(entity.getAnnotations())
                .enabled(entity.isEnabled())
                .cooldownMinutes(entity.getCooldownMinutes())
                .evaluationIntervalSeconds(entity.getEvaluationIntervalSeconds())
                .forDurationSeconds(entity.getForDurationSeconds())
                .createdBy(entity.getCreatedBy())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .firingCount(firingCount)
                .build();
    }
}
