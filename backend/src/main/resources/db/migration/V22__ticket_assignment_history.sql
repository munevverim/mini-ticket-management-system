CREATE TABLE ticket_assignment_history
(
    id                BIGSERIAL PRIMARY KEY,
    ticket_id         BIGINT REFERENCES tickets (id) ON DELETE SET NULL,
    ticket_reference  BIGINT NOT NULL,
    user_id           UUID NOT NULL REFERENCES users (id),
    assigned_at       TIMESTAMPTZ NOT NULL,
    assigned_by       UUID REFERENCES users (id) ON DELETE SET NULL,
    unassigned_at     TIMESTAMPTZ,
    unassigned_by     UUID REFERENCES users (id) ON DELETE SET NULL,
    CONSTRAINT chk_ticket_assignment_history_range
        CHECK (unassigned_at IS NULL OR unassigned_at > assigned_at)
);

CREATE INDEX idx_ticket_assignment_history_reference ON ticket_assignment_history (ticket_reference);
CREATE INDEX idx_ticket_assignment_history_user ON ticket_assignment_history (user_id);

CREATE UNIQUE INDEX uk_ticket_assignment_history_open
    ON ticket_assignment_history (ticket_reference, user_id) WHERE unassigned_at IS NULL;

INSERT INTO ticket_assignment_history (ticket_id, ticket_reference, user_id, assigned_at)
SELECT ticket_id, ticket_id, user_id, assigned_at FROM ticket_assignees;
