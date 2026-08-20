CREATE TABLE ticket_assignees
(
    ticket_id   BIGINT NOT NULL REFERENCES tickets (id) ON DELETE CASCADE,
    user_id     UUID NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    assigned_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    PRIMARY KEY (ticket_id, user_id)
);

CREATE INDEX idx_ticket_assignees_user ON ticket_assignees (user_id);

INSERT INTO ticket_assignees (ticket_id, user_id, assigned_at)
SELECT id, assigned_to, updated_at FROM tickets WHERE assigned_to IS NOT NULL;

DROP INDEX IF EXISTS idx_tickets_assigned_to;
ALTER TABLE tickets DROP COLUMN assigned_to;
