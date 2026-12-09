package com.chubb.policy.kafka.event;

import java.time.Instant;
import java.util.UUID;

/** Immutable integration event for policy review and status changes. */
public record PolicyEvent(
    UUID eventId,
    String eventType,
    UUID policyId,
    String policyNumber,
    String policyStatus,
    boolean flaggedForReview,
    Instant occurredAt
) {}
