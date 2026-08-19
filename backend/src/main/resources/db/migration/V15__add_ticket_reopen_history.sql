ALTER TABLE ticket_history
    ADD COLUMN details VARCHAR(1000);

ALTER TABLE ticket_history
    DROP CONSTRAINT chk_ticket_history_event;

ALTER TABLE ticket_history
    ADD CONSTRAINT chk_ticket_history_event
    CHECK (event_type IN
        ('CREATED','UPDATED','ASSIGNED','STATUS_CHANGED','COMMENT_ADDED','REOPENED','DELETED'));
