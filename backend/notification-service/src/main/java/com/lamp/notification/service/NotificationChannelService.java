package com.lamp.notification.service;

import com.lamp.notification.dto.NotificationChannelCreateRequest;
import com.lamp.notification.dto.NotificationChannelDto;
import com.lamp.notification.dto.NotificationChannelUpdateRequest;
import com.lamp.notification.model.NotificationChannel;
import com.lamp.notification.repository.NotificationChannelRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationChannelService {

    private final NotificationChannelRepository channelRepository;

    public List<NotificationChannelDto> getAllChannels() {
        return channelRepository.findAllByOrderByCreatedAtDesc().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public List<NotificationChannelDto> getEnabledChannels() {
        return channelRepository.findByEnabledTrueOrderByCreatedAtDesc().stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public List<NotificationChannelDto> getByType(String type) {
        return channelRepository.findByTypeOrderByCreatedAtDesc(type).stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    public Optional<NotificationChannelDto> getById(UUID id) {
        return channelRepository.findById(id).map(this::toDto);
    }

    @Transactional
    public NotificationChannelDto create(NotificationChannelCreateRequest request, UUID userId) {
        NotificationChannel channel = NotificationChannel.builder()
                .name(request.getName())
                .type(request.getType())
                .config(request.getConfig())
                .isDefault(request.getIsDefault() != null ? request.getIsDefault() : false)
                .enabled(request.getEnabled() != null ? request.getEnabled() : true)
                .createdBy(userId)
                .build();

        NotificationChannel saved = channelRepository.save(channel);
        log.info("Created notification channel: {} type: {} by user: {}", saved.getId(), saved.getType(), userId);
        return toDto(saved);
    }

    @Transactional
    public Optional<NotificationChannelDto> update(UUID id, NotificationChannelUpdateRequest request, UUID userId) {
        return channelRepository.findById(id)
                .map(channel -> {
                    if (request.getName() != null) channel.setName(request.getName());
                    if (request.getType() != null) channel.setType(request.getType());
                    if (request.getConfig() != null) channel.setConfig(request.getConfig());
                    if (request.getIsDefault() != null) channel.setDefault(request.getIsDefault());
                    if (request.getEnabled() != null) channel.setEnabled(request.getEnabled());

                    NotificationChannel saved = channelRepository.save(channel);
                    log.info("Updated notification channel: {} by user: {}", id, userId);
                    return toDto(saved);
                });
    }

    @Transactional
    public boolean delete(UUID id, UUID userId) {
        return channelRepository.findById(id)
                .map(channel -> {
                    channelRepository.delete(channel);
                    log.info("Deleted notification channel: {} by user: {}", id, userId);
                    return true;
                })
                .orElse(false);
    }

    @Transactional
    public Optional<NotificationChannelDto> toggleEnabled(UUID id, UUID userId) {
        return channelRepository.findById(id)
                .map(channel -> {
                    channel.setEnabled(!channel.isEnabled());
                    NotificationChannel saved = channelRepository.save(channel);
                    log.info("Toggled notification channel: {} enabled={} by user: {}", id, saved.isEnabled(), userId);
                    return toDto(saved);
                });
    }

    private NotificationChannelDto toDto(NotificationChannel entity) {
        return NotificationChannelDto.builder()
                .id(entity.getId())
                .name(entity.getName())
                .type(entity.getType())
                .config(entity.getConfig())
                .isDefault(entity.isDefault())
                .enabled(entity.isEnabled())
                .createdBy(entity.getCreatedBy())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }
}
