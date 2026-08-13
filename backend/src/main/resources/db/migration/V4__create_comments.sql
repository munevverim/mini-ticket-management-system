CREATE TABLE comments
(
    id BIGSERIAL PRIMARY KEY,
    ticket_id BIGINT NOT NULL REFERENCES tickets (id) ON DELETE CASCADE,
    user_id BIGINT NOT NULL REFERENCES users (id),
    message VARCHAR(2000) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL
);
CREATE INDEX idx_comments_ticket_created_at ON comments (ticket_id, created_at);
CREATE INDEX idx_comments_user_id ON comments (user_id);
