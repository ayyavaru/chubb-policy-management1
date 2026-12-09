package com.chubb.policy.kafka.consumer;

import com.chubb.policy.kafka.event.PolicyEvent;
import com.chubb.policy.kafka.domain.ProcessedPolicyEvent;
import com.chubb.policy.kafka.repository.ProcessedPolicyEventRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class PolicyEventConsumer {
    private static final Logger log = LoggerFactory.getLogger(PolicyEventConsumer.class);
    private final ObjectMapper objectMapper;
    private final ProcessedPolicyEventRepository processedEvents;

    public PolicyEventConsumer(ObjectMapper objectMapper, ProcessedPolicyEventRepository processedEvents) {
        this.objectMapper = objectMapper;
        this.processedEvents = processedEvents;
    }

    /**
     * The unique event_id constraint is the idempotency boundary. A redelivery
     * after a crash or Kafka retry is acknowledged without repeating the effect.
     */
    @KafkaListener(topics = "${app.kafka.policy-events-topic:policy-review-events}",
                   groupId = "${spring.kafka.consumer.group-id:chubb-policy-audit}")
    @Transactional
    public void consume(String payload) throws Exception {
        PolicyEvent event = objectMapper.readValue(payload, PolicyEvent.class);
        if (event.eventId() == null || event.policyId() == null || event.eventType() == null) {
            throw new IllegalArgumentException("Policy event is missing required identifiers");
        }
        if (processedEvents.existsByEventId(event.eventId().toString())) {
            log.info("Ignoring duplicate policy event eventId={}", event.eventId());
            return;
        }
        processedEvents.save(new ProcessedPolicyEvent(
            event.eventId(), event.eventType(), event.policyId(), event.policyNumber()));
        log.info("Processed policy event eventId={} type={} policyNumber={}",
            event.eventId(), event.eventType(), event.policyNumber());
    }
}
