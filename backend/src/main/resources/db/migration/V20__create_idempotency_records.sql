CREATE TABLE idempotency_records (
    id BIGSERIAL PRIMARY KEY,
    user_id UUID NOT NULL,
    operation VARCHAR(100) NOT NULL,
    idempotency_key VARCHAR(100) NOT NULL,
    request_hash VARCHAR(64) NOT NULL,
    response_body TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_idempotency_records_user
        FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT uk_idempotency_records_user_operation_key
        UNIQUE (user_id, operation, idempotency_key)
);

CREATE INDEX idx_idempotency_records_created_at ON idempotency_records(created_at);
