package com.lamp.notification.repository;

import com.lamp.notification.model.NotificationChannel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface NotificationChannelRepository extends JpaRepository<NotificationChannel, UUID> {

    List<NotificationChannel> findByEnabledTrueOrderByCreatedAtDesc();

    List<NotificationChannel> findByTypeOrderByCreatedAtDesc(String type);

    List<NotificationChannel> findByIsDefaultTrueAndEnabledTrue();

    List<NotificationChannel> findByIdIn(List<UUID> ids);

    List<NotificationChannel> findAllByOrderByCreatedAtDesc();
}
