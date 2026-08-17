CREATE TABLE sla_policies
(
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    priority VARCHAR(30) NOT NULL,
    version INTEGER NOT NULL,
    response_target_seconds BIGINT NOT NULL,
    resolution_target_seconds BIGINT NOT NULL,
    active BOOLEAN NOT NULL,
    effective_from TIMESTAMPTZ NOT NULL,
    effective_to TIMESTAMPTZ,
    CONSTRAINT chk_sla_policy_priority CHECK (priority IN ('LOW','MEDIUM','HIGH','CRITICAL')),
    CONSTRAINT chk_sla_policy_version CHECK (version > 0),
    CONSTRAINT chk_sla_policy_response_target CHECK (response_target_seconds > 0),
    CONSTRAINT chk_sla_policy_resolution_target CHECK (resolution_target_seconds > 0),
    CONSTRAINT chk_sla_policy_effective_range CHECK (effective_to IS NULL OR effective_to > effective_from),
    CONSTRAINT uk_sla_policy_priority_version UNIQUE (priority, version)
);

CREATE UNIQUE INDEX uk_sla_policy_active_priority
    ON sla_policies (priority) WHERE active = TRUE AND effective_to IS NULL;

INSERT INTO sla_policies
    (name, priority, version, response_target_seconds, resolution_target_seconds, active, effective_from)
VALUES
    ('Default', 'CRITICAL', 1, 900, 14400, TRUE, TIMESTAMPTZ '1970-01-01 00:00:00+00'),
    ('Default', 'HIGH', 1, 3600, 28800, TRUE, TIMESTAMPTZ '1970-01-01 00:00:00+00'),
    ('Default', 'MEDIUM', 1, 14400, 86400, TRUE, TIMESTAMPTZ '1970-01-01 00:00:00+00'),
    ('Default', 'LOW', 1, 28800, 259200, TRUE, TIMESTAMPTZ '1970-01-01 00:00:00+00');

CREATE TABLE ticket_slas
(
    id BIGSERIAL PRIMARY KEY,
    ticket_id BIGINT NOT NULL REFERENCES tickets (id) ON DELETE CASCADE,
    policy_id BIGINT NOT NULL REFERENCES sla_policies (id),
    policy_version INTEGER NOT NULL,
    response_target_seconds BIGINT NOT NULL,
    resolution_target_seconds BIGINT NOT NULL,
    started_at TIMESTAMPTZ NOT NULL,
    response_due_at TIMESTAMPTZ NOT NULL,
    first_response_at TIMESTAMPTZ,
    first_responded_by BIGINT REFERENCES users (id) ON DELETE SET NULL,
    response_state VARCHAR(20) NOT NULL,
    resolution_due_at TIMESTAMPTZ NOT NULL,
    resolved_at TIMESTAMPTZ,
    resolved_by BIGINT REFERENCES users (id) ON DELETE SET NULL,
    resolution_state VARCHAR(20) NOT NULL,
    closed_at TIMESTAMPTZ,
    closed_by BIGINT REFERENCES users (id) ON DELETE SET NULL,
    CONSTRAINT uk_ticket_slas_ticket UNIQUE (ticket_id),
    CONSTRAINT chk_ticket_sla_response_state CHECK (response_state IN ('PENDING','MET','BREACHED')),
    CONSTRAINT chk_ticket_sla_resolution_state CHECK (resolution_state IN ('PENDING','MET','BREACHED'))
);

INSERT INTO ticket_slas
    (ticket_id, policy_id, policy_version, response_target_seconds, resolution_target_seconds,
     started_at, response_due_at, first_response_at, response_state,
     resolution_due_at, resolved_at, resolution_state, closed_at)
SELECT t.id, p.id, p.version, p.response_target_seconds, p.resolution_target_seconds,
       t.created_at, t.sla_response_due_at, t.first_response_at,
       CASE WHEN t.first_response_at IS NULL THEN 'PENDING'
            WHEN t.first_response_at <= t.sla_response_due_at THEN 'MET' ELSE 'BREACHED' END,
       t.sla_resolution_due_at, t.resolved_at,
       CASE WHEN t.resolved_at IS NULL THEN 'PENDING'
            WHEN t.resolved_at <= t.sla_resolution_due_at THEN 'MET' ELSE 'BREACHED' END,
       t.closed_at
FROM tickets t
JOIN sla_policies p ON p.priority = t.priority AND p.version = 1;

CREATE INDEX idx_ticket_slas_response_due_pending
    ON ticket_slas (response_due_at) WHERE first_response_at IS NULL;
CREATE INDEX idx_ticket_slas_resolution_due_pending
    ON ticket_slas (resolution_due_at) WHERE resolved_at IS NULL;
CREATE INDEX idx_ticket_slas_resolved_by ON ticket_slas (resolved_by) WHERE resolved_by IS NOT NULL;

DROP INDEX IF EXISTS idx_tickets_sla_response_due;
DROP INDEX IF EXISTS idx_tickets_sla_resolution_due;
DROP INDEX IF EXISTS idx_tickets_resolved_at;
DROP INDEX IF EXISTS idx_tickets_closed_at;

ALTER TABLE tickets
    DROP COLUMN first_response_at,
    DROP COLUMN resolved_at,
    DROP COLUMN closed_at,
    DROP COLUMN sla_response_due_at,
    DROP COLUMN sla_resolution_due_at;
