CREATE TABLE automation_rules
(
    id            BIGSERIAL PRIMARY KEY,
    name          VARCHAR(150) NOT NULL,
    description   VARCHAR(500),
    trigger_type  VARCHAR(40)  NOT NULL,
    conditions    TEXT         NOT NULL,
    actions       TEXT         NOT NULL,
    enabled       BOOLEAN      NOT NULL DEFAULT TRUE,
    priority      INT          NOT NULL DEFAULT 0,
    created_by    UUID         NOT NULL REFERENCES users (id),
    created_at    TIMESTAMPTZ  NOT NULL,
    updated_at    TIMESTAMPTZ  NOT NULL
);

CREATE INDEX idx_automation_rules_trigger ON automation_rules (trigger_type) WHERE enabled = TRUE;

CREATE TABLE automation_events
(
    id             BIGSERIAL PRIMARY KEY,
    aggregate_type VARCHAR(40) NOT NULL,
    aggregate_id   BIGINT      NOT NULL,
    trigger_type   VARCHAR(40) NOT NULL,
    payload        TEXT        NOT NULL,
    created_at     TIMESTAMPTZ NOT NULL,
    processed_at   TIMESTAMPTZ
);

CREATE INDEX idx_automation_events_unprocessed ON automation_events (created_at) WHERE processed_at IS NULL;

CREATE TABLE automation_execution_logs
(
    id            BIGSERIAL PRIMARY KEY,
    rule_id       BIGINT       NOT NULL REFERENCES automation_rules (id) ON DELETE CASCADE,
    event_id      BIGINT       NOT NULL REFERENCES automation_events (id) ON DELETE CASCADE,
    matched       BOOLEAN      NOT NULL,
    status        VARCHAR(20)  NOT NULL,
    error_message VARCHAR(1000),
    executed_at   TIMESTAMPTZ  NOT NULL
);

CREATE INDEX idx_automation_execution_logs_rule ON automation_execution_logs (rule_id, executed_at DESC);
