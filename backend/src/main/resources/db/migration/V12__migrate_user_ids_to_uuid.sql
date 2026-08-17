-- Only users use UUID identities. High-volume business and technical entities keep BIGINT keys.
-- Outbox originally used UUID, so migrate that technical key to BIGINT without touching event relationships.
ALTER TABLE outbox_events ADD COLUMN bigint_id BIGSERIAL;
ALTER TABLE outbox_events DROP CONSTRAINT outbox_events_pkey;
ALTER TABLE outbox_events DROP COLUMN id;
ALTER TABLE outbox_events RENAME COLUMN bigint_id TO id;
ALTER TABLE outbox_events ADD PRIMARY KEY (id);

ALTER TABLE users ADD COLUMN uuid_id UUID;
UPDATE users SET uuid_id = gen_random_uuid();

-- Build shadow UUID foreign keys for every relationship that points to a user.
ALTER TABLE tickets ADD COLUMN created_by_uuid UUID, ADD COLUMN assigned_to_uuid UUID;
UPDATE tickets t SET created_by_uuid = u.uuid_id FROM users u WHERE u.id = t.created_by;
UPDATE tickets t SET assigned_to_uuid = u.uuid_id FROM users u WHERE u.id = t.assigned_to;

ALTER TABLE refresh_sessions ADD COLUMN user_id_uuid UUID;
UPDATE refresh_sessions s SET user_id_uuid = u.uuid_id FROM users u WHERE u.id = s.user_id;

ALTER TABLE comments ADD COLUMN user_id_uuid UUID;
UPDATE comments c SET user_id_uuid = u.uuid_id FROM users u WHERE u.id = c.user_id;

ALTER TABLE notifications ADD COLUMN recipient_id_uuid UUID, ADD COLUMN actor_id_uuid UUID;
UPDATE notifications n SET recipient_id_uuid = u.uuid_id FROM users u WHERE u.id = n.recipient_id;
UPDATE notifications n SET actor_id_uuid = u.uuid_id FROM users u WHERE u.id = n.actor_id;

ALTER TABLE password_reset_tokens ADD COLUMN user_id_uuid UUID;
UPDATE password_reset_tokens p SET user_id_uuid = u.uuid_id FROM users u WHERE u.id = p.user_id;

ALTER TABLE ticket_slas
    ADD COLUMN first_responded_by_uuid UUID,
    ADD COLUMN resolved_by_uuid UUID,
    ADD COLUMN closed_by_uuid UUID;
UPDATE ticket_slas s SET first_responded_by_uuid = u.uuid_id FROM users u WHERE u.id = s.first_responded_by;
UPDATE ticket_slas s SET resolved_by_uuid = u.uuid_id FROM users u WHERE u.id = s.resolved_by;
UPDATE ticket_slas s SET closed_by_uuid = u.uuid_id FROM users u WHERE u.id = s.closed_by;

-- Unpublished messages must match the new user-ID API contract. Notification and ticket IDs stay numeric.
UPDATE outbox_events o
SET payload = jsonb_set(
        jsonb_set(o.payload::jsonb, '{recipientId}', to_jsonb(n.recipient_id_uuid::text)),
        '{notification,actorId}', to_jsonb(n.actor_id_uuid::text)
    )::text
FROM notifications n
WHERE o.aggregate_type = 'NOTIFICATION' AND o.aggregate_id = n.id;

-- Remove only foreign keys that reference users; all other BIGINT relationships remain intact.
DO $$
DECLARE constraint_record RECORD;
BEGIN
    FOR constraint_record IN
        SELECT conrelid::regclass AS table_name, conname
        FROM pg_constraint
        WHERE contype = 'f' AND confrelid = 'users'::regclass
    LOOP
        EXECUTE format('ALTER TABLE %s DROP CONSTRAINT %I', constraint_record.table_name, constraint_record.conname);
    END LOOP;
END $$;

ALTER TABLE users DROP CONSTRAINT users_pkey;

ALTER TABLE tickets DROP COLUMN created_by, DROP COLUMN assigned_to;
ALTER TABLE refresh_sessions DROP COLUMN user_id;
ALTER TABLE comments DROP COLUMN user_id;
ALTER TABLE notifications DROP COLUMN recipient_id, DROP COLUMN actor_id;
ALTER TABLE password_reset_tokens DROP COLUMN user_id;
ALTER TABLE ticket_slas DROP COLUMN first_responded_by, DROP COLUMN resolved_by, DROP COLUMN closed_by;
ALTER TABLE users DROP COLUMN id;

ALTER TABLE users RENAME COLUMN uuid_id TO id;
ALTER TABLE tickets RENAME COLUMN created_by_uuid TO created_by;
ALTER TABLE tickets RENAME COLUMN assigned_to_uuid TO assigned_to;
ALTER TABLE refresh_sessions RENAME COLUMN user_id_uuid TO user_id;
ALTER TABLE comments RENAME COLUMN user_id_uuid TO user_id;
ALTER TABLE notifications RENAME COLUMN recipient_id_uuid TO recipient_id;
ALTER TABLE notifications RENAME COLUMN actor_id_uuid TO actor_id;
ALTER TABLE password_reset_tokens RENAME COLUMN user_id_uuid TO user_id;
ALTER TABLE ticket_slas RENAME COLUMN first_responded_by_uuid TO first_responded_by;
ALTER TABLE ticket_slas RENAME COLUMN resolved_by_uuid TO resolved_by;
ALTER TABLE ticket_slas RENAME COLUMN closed_by_uuid TO closed_by;

ALTER TABLE users ALTER COLUMN id SET NOT NULL, ADD PRIMARY KEY (id);
ALTER TABLE tickets
    ALTER COLUMN created_by SET NOT NULL,
    ADD FOREIGN KEY (created_by) REFERENCES users (id),
    ADD FOREIGN KEY (assigned_to) REFERENCES users (id);
ALTER TABLE refresh_sessions
    ALTER COLUMN user_id SET NOT NULL,
    ADD FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE;
ALTER TABLE comments
    ALTER COLUMN user_id SET NOT NULL,
    ADD FOREIGN KEY (user_id) REFERENCES users (id);
ALTER TABLE notifications
    ALTER COLUMN recipient_id SET NOT NULL,
    ALTER COLUMN actor_id SET NOT NULL,
    ADD FOREIGN KEY (recipient_id) REFERENCES users (id),
    ADD FOREIGN KEY (actor_id) REFERENCES users (id);
ALTER TABLE password_reset_tokens
    ALTER COLUMN user_id SET NOT NULL,
    ADD FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE;
ALTER TABLE ticket_slas
    ADD FOREIGN KEY (first_responded_by) REFERENCES users (id) ON DELETE SET NULL,
    ADD FOREIGN KEY (resolved_by) REFERENCES users (id) ON DELETE SET NULL,
    ADD FOREIGN KEY (closed_by) REFERENCES users (id) ON DELETE SET NULL;

CREATE INDEX idx_tickets_created_by ON tickets (created_by);
CREATE INDEX idx_tickets_assigned_to ON tickets (assigned_to);
CREATE INDEX idx_refresh_sessions_user_id ON refresh_sessions (user_id);
CREATE INDEX idx_notifications_recipient_unread ON notifications (recipient_id, read_at);
CREATE INDEX idx_password_reset_user ON password_reset_tokens (user_id);
CREATE INDEX idx_ticket_slas_resolved_by ON ticket_slas (resolved_by) WHERE resolved_by IS NOT NULL;
