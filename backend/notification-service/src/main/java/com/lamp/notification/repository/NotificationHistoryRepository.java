package com.lamp.notification.repository;

import com.lamp.notification.model.NotificationHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface NotificationHistoryRepository extends JpaRepository<NotificationHistory, UUID> {

    List<NotificationHistory> findByAlertInstanceIdOrderByCreatedAtDesc(UUID alertInstanceId);

    List<NotificationHistory> findByChannelIdOrderByCreatedAtDesc(UUID channelId);

    List<NotificationHistory> findByStatusOrderByCreatedAtDesc(String status);

    List<NotificationHistory> findByCreatedAtBetweenOrderByCreatedAtDesc(Instant start, Instant end);

    List<NotificationHistory> findAllByOrderByCreatedAtDesc();

    long countByStatus(String status);
}
