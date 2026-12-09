package com.chubb.policy.kafka.producer;

import com.chubb.policy.kafka.event.PolicyEventRequested;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

@Component
public class PolicyEventPublisher {
    private static final Logger log = LoggerFactory.getLogger(PolicyEventPublisher.class);
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;
    private final String topic;

    public PolicyEventPublisher(KafkaTemplate<String, String> kafkaTemplate,
                                ObjectMapper objectMapper,
                                @Value("${app.kafka.policy-events-topic:policy-review-events}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
        this.topic = topic;
    }

    /** Publish only after the policy database transaction commits. */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publishAfterCommit(PolicyEventRequested requested) {
        try {
            String payload = objectMapper.writeValueAsString(requested.event());
            kafkaTemplate.send(topic, requested.event().policyId().toString(), payload)
                .whenComplete((result, error) -> {
                    if (error != null) {
                        log.error("Kafka publish failed for eventId={}", requested.event().eventId(), error);
                    } else {
                        log.info("Published policy event eventId={} topic={} partition={} offset={}",
                            requested.event().eventId(), topic,
                            result.getRecordMetadata().partition(), result.getRecordMetadata().offset());
                    }
                });
        } catch (JsonProcessingException ex) {
            log.error("Could not serialize policy event eventId={}", requested.event().eventId(), ex);
        }
    }
}
