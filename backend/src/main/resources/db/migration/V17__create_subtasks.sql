CREATE TABLE subtasks (
    id BIGSERIAL PRIMARY KEY,
    version BIGINT NOT NULL DEFAULT 0,
    ticket_id BIGINT NOT NULL REFERENCES tickets(id) ON DELETE CASCADE,
    title VARCHAR(200) NOT NULL,
    description VARCHAR(1000),
    status VARCHAR(30) NOT NULL,
    assigned_to UUID REFERENCES users(id) ON DELETE SET NULL,
    created_by UUID NOT NULL REFERENCES users(id),
    completed_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT chk_subtasks_status CHECK (status IN ('TODO', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED'))
);

CREATE INDEX idx_subtasks_ticket ON subtasks(ticket_id);
CREATE INDEX idx_subtasks_assignee_status ON subtasks(assigned_to, status);

CREATE TABLE subtask_history (
    id BIGSERIAL PRIMARY KEY,
    subtask_id BIGINT REFERENCES subtasks(id) ON DELETE SET NULL,
    subtask_reference BIGINT NOT NULL,
    subtask_title VARCHAR(200) NOT NULL,
    ticket_id BIGINT NOT NULL REFERENCES tickets(id) ON DELETE CASCADE,
    actor_id UUID REFERENCES users(id) ON DELETE SET NULL,
    event_type VARCHAR(40) NOT NULL,
    old_value VARCHAR(1000),
    new_value VARCHAR(1000),
    occurred_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT chk_subtask_history_event CHECK (event_type IN
        ('CREATED', 'UPDATED', 'ASSIGNED', 'UNASSIGNED', 'STATUS_CHANGED', 'COMPLETED', 'REOPENED', 'CANCELLED', 'DELETED'))
);

CREATE INDEX idx_subtask_history_subtask ON subtask_history(subtask_reference, occurred_at);
CREATE INDEX idx_subtask_history_ticket ON subtask_history(ticket_id, occurred_at);
