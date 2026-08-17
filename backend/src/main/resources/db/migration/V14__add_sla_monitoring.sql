ALTER TABLE ticket_slas
    ADD COLUMN response_warning_sent_at TIMESTAMPTZ,
    ADD COLUMN response_breach_notified_at TIMESTAMPTZ,
    ADD COLUMN resolution_warning_sent_at TIMESTAMPTZ,
    ADD COLUMN resolution_breach_notified_at TIMESTAMPTZ;

ALTER TABLE notifications ALTER COLUMN actor_id DROP NOT NULL;
