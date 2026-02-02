package com.lamp.notification.service;

import com.lamp.notification.dto.NotificationHistoryDto;
import com.lamp.notification.model.NotificationChannel;
import com.lamp.notification.model.NotificationHistory;
import com.lamp.notification.repository.NotificationChannelRepository;
import com.lamp.notification.repository.NotificationHistoryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationHistoryService {

    private final NotificationHistoryRepository historyRepository;
    private final NotificationChannelRepository channelRepository;

    public List<NotificationHistoryDto> getAll() {
        return historyRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public List<NotificationHistoryDto> getByAlertInstance(UUID alertInstanceId) {
        return historyRepository.findByAlertInstanceIdOrderByCreatedAtDesc(alertInstanceId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public List<NotificationHistoryDto> getByChannel(UUID channelId) {
        return historyRepository.findByChannelIdOrderByCreatedAtDesc(channelId).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public List<NotificationHistoryDto> getByStatus(String status) {
        return historyRepository.findByStatusOrderByCreatedAtDesc(status).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public List<NotificationHistoryDto> getByTimeRange(Instant start, Instant end) {
        return historyRepository.findByCreatedAtBetweenOrderByCreatedAtDesc(start, end).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public Optional<NotificationHistoryDto> getById(UUID id) {
        return historyRepository.findById(id).map(this::toDto);
    }

    private NotificationHistoryDto toDto(NotificationHistory entity) {
        String channelName = null;
        if (entity.getChannelId() != null) {
            channelName = channelRepository.findById(entity.getChannelId())
                    .map(NotificationChannel::getName)
                    .orElse(null);
        }

        return NotificationHistoryDto.builder()
                .id(entity.getId())
                .alertInstanceId(entity.getAlertInstanceId())
                .channelId(entity.getChannelId())
                .channelType(entity.getChannelType())
                .channelName(channelName)
                .status(entity.getStatus())
                .errorMessage(entity.getErrorMessage())
                .retryCount(entity.getRetryCount())
                .sentAt(entity.getSentAt())
                .createdAt(entity.getCreatedAt())
                .build();
    }
}
