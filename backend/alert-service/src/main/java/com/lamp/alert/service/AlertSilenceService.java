package com.lamp.alert.service;

import com.lamp.alert.dto.AlertSilenceCreateRequest;
import com.lamp.alert.dto.AlertSilenceDto;
import com.lamp.alert.model.AlertSilence;
import com.lamp.alert.repository.AlertSilenceRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class AlertSilenceService {

    private final AlertSilenceRepository alertSilenceRepository;

    public List<AlertSilenceDto> getAllSilences() {
        return alertSilenceRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public List<AlertSilenceDto> getActiveSilences() {
        return alertSilenceRepository.findActiveSilences(Instant.now()).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public Optional<AlertSilenceDto> getById(UUID id) {
        return alertSilenceRepository.findById(id).map(this::toDto);
    }

    @Transactional
    public AlertSilenceDto create(AlertSilenceCreateRequest request, UUID userId) {
        AlertSilence silence = AlertSilence.builder()
                .matchers(request.getMatchers())
                .startsAt(request.getStartsAt())
                .endsAt(request.getEndsAt())
                .comment(request.getComment())
                .createdBy(userId)
                .build();

        AlertSilence saved = alertSilenceRepository.save(silence);
        log.info("Created alert silence: {} by user: {}", saved.getId(), userId);
        return toDto(saved);
    }

    @Transactional
    public boolean delete(UUID id, UUID userId) {
        return alertSilenceRepository.findById(id)
                .map(silence -> {
                    alertSilenceRepository.delete(silence);
                    log.info("Deleted alert silence: {} by user: {}", id, userId);
                    return true;
                })
                .orElse(false);
    }

    @Transactional
    public Optional<AlertSilenceDto> expire(UUID id, UUID userId) {
        return alertSilenceRepository.findById(id)
                .map(silence -> {
                    silence.setEndsAt(Instant.now());
                    AlertSilence saved = alertSilenceRepository.save(silence);
                    log.info("Expired alert silence: {} by user: {}", id, userId);
                    return toDto(saved);
                });
    }

    private AlertSilenceDto toDto(AlertSilence entity) {
        Instant now = Instant.now();
        String status;
        if (now.isBefore(entity.getStartsAt())) {
            status = "pending";
        } else if (now.isAfter(entity.getEndsAt())) {
            status = "expired";
        } else {
            status = "active";
        }

        return AlertSilenceDto.builder()
                .id(entity.getId())
                .matchers(entity.getMatchers())
                .startsAt(entity.getStartsAt())
                .endsAt(entity.getEndsAt())
                .comment(entity.getComment())
                .createdBy(entity.getCreatedBy())
                .createdAt(entity.getCreatedAt())
                .status(status)
                .build();
    }
}
