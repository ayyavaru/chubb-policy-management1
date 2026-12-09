package com.chubb.policy.kafka.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "processed_policy_events",
       uniqueConstraints = @UniqueConstraint(name = "uk_processed_policy_event_id", columnNames = "event_id"))
public class ProcessedPolicyEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "event_id", nullable = false, unique = true, length = 36)
    private String eventId;

    @Column(name = "event_type", nullable = false, length = 80)
    private String eventType;

    @Column(name = "policy_id", nullable = false, length = 36)
    private String policyId;

    @Column(name = "policy_number", nullable = false, length = 30)
    private String policyNumber;

    @Column(name = "processed_at", nullable = false)
    private Instant processedAt;

    protected ProcessedPolicyEvent() {}

    public ProcessedPolicyEvent(UUID eventId, String eventType, UUID policyId, String policyNumber) {
        this.eventId = eventId.toString();
        this.eventType = eventType;
        this.policyId = policyId.toString();
        this.policyNumber = policyNumber;
        this.processedAt = Instant.now();
    }
}
