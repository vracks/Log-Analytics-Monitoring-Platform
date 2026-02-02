package com.lamp.alert.repository;

import com.lamp.alert.model.AlertSilence;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Repository
public interface AlertSilenceRepository extends JpaRepository<AlertSilence, UUID> {

    @Query("SELECT s FROM AlertSilence s WHERE s.startsAt <= :now AND s.endsAt >= :now ORDER BY s.createdAt DESC")
    List<AlertSilence> findActiveSilences(Instant now);

    List<AlertSilence> findAllByOrderByCreatedAtDesc();

    List<AlertSilence> findByCreatedByOrderByCreatedAtDesc(UUID userId);
}
