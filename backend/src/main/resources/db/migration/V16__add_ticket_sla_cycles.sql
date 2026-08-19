ALTER TABLE ticket_slas
    ADD COLUMN current_cycle INTEGER NOT NULL DEFAULT 1,
    ADD CONSTRAINT chk_ticket_sla_current_cycle CHECK (current_cycle > 0);

CREATE TABLE ticket_sla_cycles (
    id BIGSERIAL PRIMARY KEY,
    ticket_id BIGINT NOT NULL REFERENCES tickets(id) ON DELETE CASCADE,
    cycle_number INTEGER NOT NULL,
    policy_id BIGINT NOT NULL REFERENCES sla_policies(id),
    policy_version INTEGER NOT NULL,
    response_target_seconds BIGINT NOT NULL,
    resolution_target_seconds BIGINT NOT NULL,
    started_at TIMESTAMPTZ NOT NULL,
    response_due_at TIMESTAMPTZ NOT NULL,
    first_response_at TIMESTAMPTZ,
    first_responded_by UUID REFERENCES users(id) ON DELETE SET NULL,
    response_state VARCHAR(20) NOT NULL,
    resolution_due_at TIMESTAMPTZ NOT NULL,
    resolved_at TIMESTAMPTZ,
    resolved_by UUID REFERENCES users(id) ON DELETE SET NULL,
    resolution_state VARCHAR(20) NOT NULL,
    closed_at TIMESTAMPTZ,
    closed_by UUID REFERENCES users(id) ON DELETE SET NULL,
    reopened_at TIMESTAMPTZ NOT NULL,
    reopened_by UUID NOT NULL REFERENCES users(id),
    CONSTRAINT uk_ticket_sla_cycle UNIQUE(ticket_id, cycle_number),
    CONSTRAINT chk_ticket_sla_cycle_response_state CHECK (response_state IN ('PENDING','MET','BREACHED')),
    CONSTRAINT chk_ticket_sla_cycle_resolution_state CHECK (resolution_state IN ('PENDING','MET','BREACHED'))
);

CREATE INDEX idx_ticket_sla_cycles_ticket ON ticket_sla_cycles(ticket_id, cycle_number);
CREATE INDEX idx_ticket_sla_cycles_closed_at ON ticket_sla_cycles(closed_at) WHERE closed_at IS NOT NULL;
