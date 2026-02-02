package com.lamp.alert.repository;

import com.lamp.alert.model.AlertInstance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AlertInstanceRepository extends JpaRepository<AlertInstance, UUID> {

    List<AlertInstance> findByStatusOrderByTriggeredAtDesc(String status);

    List<AlertInstance> findByRuleIdOrderByTriggeredAtDesc(UUID ruleId);

    List<AlertInstance> findByStatusInOrderByTriggeredAtDesc(List<String> statuses);

    Optional<AlertInstance> findByRuleIdAndFingerprintAndStatus(UUID ruleId, String fingerprint, String status);

    List<AlertInstance> findByTriggeredAtBetweenOrderByTriggeredAtDesc(Instant start, Instant end);

    List<AlertInstance> findAllByOrderByTriggeredAtDesc();

    long countByStatus(String status);
}
