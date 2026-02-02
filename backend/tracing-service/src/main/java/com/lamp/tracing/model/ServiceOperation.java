package com.lamp.tracing.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "service_operations", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"service_id", "name"})
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ServiceOperation {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "service_id")
    private UUID serviceId;

    @Column(nullable = false)
    private String name;

    @Column(name = "span_kind")
    private String spanKind;

    @Column(name = "first_seen_at", nullable = false)
    private Instant firstSeenAt;

    @Column(name = "last_seen_at", nullable = false)
    private Instant lastSeenAt;
}
