package com.lamp.alert.model;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "alert_rules")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EntityListeners(AuditingEntityListener.class)
public class AlertRule {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private String name;

    private String description;

    @Column(nullable = false)
    private String type;

    @Column(nullable = false)
    private String source;

    @Column(nullable = false)
    private String query;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "condition", columnDefinition = "jsonb", nullable = false)
    private Map<String, Object> condition;

    @Column(nullable = false)
    private String severity;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(name = "notification_channels", columnDefinition = "uuid[]")
    @Builder.Default
    private UUID[] notificationChannels = new UUID[0];

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, String> labels = Map.of();

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    @Builder.Default
    private Map<String, String> annotations = Map.of();

    @Builder.Default
    private boolean enabled = true;

    @Column(name = "cooldown_minutes")
    @Builder.Default
    private int cooldownMinutes = 5;

    @Column(name = "evaluation_interval_seconds")
    @Builder.Default
    private int evaluationIntervalSeconds = 60;

    @Column(name = "for_duration_seconds")
    @Builder.Default
    private int forDurationSeconds = 0;

    @Column(name = "created_by")
    private UUID createdBy;

    @CreatedDate
    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at")
    private Instant updatedAt;
}
