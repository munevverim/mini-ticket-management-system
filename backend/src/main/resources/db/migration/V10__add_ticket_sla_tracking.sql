ALTER TABLE tickets
    ADD COLUMN first_response_at TIMESTAMPTZ,
    ADD COLUMN resolved_at TIMESTAMPTZ,
    ADD COLUMN closed_at TIMESTAMPTZ,
    ADD COLUMN sla_response_due_at TIMESTAMPTZ,
    ADD COLUMN sla_resolution_due_at TIMESTAMPTZ;

UPDATE tickets
SET sla_response_due_at = created_at + CASE priority
        WHEN 'CRITICAL' THEN INTERVAL '15 minutes'
        WHEN 'HIGH' THEN INTERVAL '1 hour'
        WHEN 'MEDIUM' THEN INTERVAL '4 hours'
        ELSE INTERVAL '8 hours'
    END,
    sla_resolution_due_at = created_at + CASE priority
        WHEN 'CRITICAL' THEN INTERVAL '4 hours'
        WHEN 'HIGH' THEN INTERVAL '8 hours'
        WHEN 'MEDIUM' THEN INTERVAL '24 hours'
        ELSE INTERVAL '72 hours'
    END,
    first_response_at = CASE WHEN status <> 'OPEN' THEN updated_at END,
    resolved_at = CASE WHEN status IN ('RESOLVED', 'CLOSED') THEN updated_at END,
    closed_at = CASE WHEN status = 'CLOSED' THEN updated_at END;

ALTER TABLE tickets
    ALTER COLUMN sla_response_due_at SET NOT NULL,
    ALTER COLUMN sla_resolution_due_at SET NOT NULL;

CREATE INDEX idx_tickets_sla_response_due ON tickets (sla_response_due_at)
    WHERE first_response_at IS NULL;
CREATE INDEX idx_tickets_sla_resolution_due ON tickets (sla_resolution_due_at)
    WHERE resolved_at IS NULL;
CREATE INDEX idx_tickets_resolved_at ON tickets (resolved_at);
CREATE INDEX idx_tickets_closed_at ON tickets (closed_at);
