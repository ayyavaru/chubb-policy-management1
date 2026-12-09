package com.chubb.policy.kafka.repository;

import com.chubb.policy.kafka.domain.ProcessedPolicyEvent;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcessedPolicyEventRepository extends JpaRepository<ProcessedPolicyEvent, Long> {
    boolean existsByEventId(String eventId);
}
