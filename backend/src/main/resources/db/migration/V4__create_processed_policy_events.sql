CREATE TABLE processed_policy_events (
    id BIGSERIAL PRIMARY KEY,
    event_id VARCHAR(36) NOT NULL,
    event_type VARCHAR(80) NOT NULL,
    policy_id VARCHAR(36) NOT NULL,
    policy_number VARCHAR(30) NOT NULL,
    processed_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT uk_processed_policy_event_id UNIQUE (event_id)
);
CREATE INDEX idx_processed_policy_events_policy_id ON processed_policy_events(policy_id);
