CREATE TABLE ticket_categories (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    sort_order INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE ticket_subcategories (
    id BIGSERIAL PRIMARY KEY,
    category_id BIGINT NOT NULL REFERENCES ticket_categories(id),
    code VARCHAR(50) NOT NULL,
    name VARCHAR(100) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    sort_order INTEGER NOT NULL DEFAULT 0,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_ticket_subcategory_category_code UNIQUE(category_id, code)
);

INSERT INTO ticket_categories(code, name, sort_order) VALUES
    ('TECHNICAL_SUPPORT', 'Teknik Destek', 10),
    ('SOFTWARE', 'Yazılım', 20),
    ('HARDWARE', 'Donanım', 30),
    ('OTHER', 'Diğer', 40);

INSERT INTO ticket_subcategories(category_id, code, name, sort_order)
SELECT id, 'SERVER', 'Sunucu', 10 FROM ticket_categories WHERE code='TECHNICAL_SUPPORT'
UNION ALL SELECT id, 'EMAIL', 'E-posta', 20 FROM ticket_categories WHERE code='TECHNICAL_SUPPORT'
UNION ALL SELECT id, 'NETWORK', 'Ağ', 30 FROM ticket_categories WHERE code='TECHNICAL_SUPPORT'
UNION ALL SELECT id, 'APPLICATION', 'Uygulama', 10 FROM ticket_categories WHERE code='SOFTWARE'
UNION ALL SELECT id, 'ERP', 'ERP', 20 FROM ticket_categories WHERE code='SOFTWARE'
UNION ALL SELECT id, 'COMPUTER', 'Bilgisayar', 10 FROM ticket_categories WHERE code='HARDWARE'
UNION ALL SELECT id, 'PRINTER', 'Yazıcı', 20 FROM ticket_categories WHERE code='HARDWARE'
UNION ALL SELECT id, 'GENERAL', 'Genel', 10 FROM ticket_categories WHERE code='OTHER';

ALTER TABLE tickets ADD COLUMN category_id BIGINT, ADD COLUMN subcategory_id BIGINT;
UPDATE tickets SET
    category_id=(SELECT id FROM ticket_categories WHERE code='TECHNICAL_SUPPORT'),
    subcategory_id=(SELECT id FROM ticket_subcategories WHERE code='SERVER');
ALTER TABLE tickets
    ALTER COLUMN category_id SET NOT NULL,
    ALTER COLUMN subcategory_id SET NOT NULL,
    ADD CONSTRAINT fk_tickets_category FOREIGN KEY(category_id) REFERENCES ticket_categories(id),
    ADD CONSTRAINT fk_tickets_subcategory FOREIGN KEY(subcategory_id) REFERENCES ticket_subcategories(id);
CREATE INDEX idx_tickets_category ON tickets(category_id);
CREATE INDEX idx_tickets_subcategory ON tickets(subcategory_id);

CREATE TABLE ticket_history (
    id BIGSERIAL PRIMARY KEY,
    ticket_id BIGINT REFERENCES tickets(id) ON DELETE SET NULL,
    ticket_reference BIGINT NOT NULL,
    ticket_title VARCHAR(200) NOT NULL,
    actor_id UUID NOT NULL REFERENCES users(id),
    event_type VARCHAR(30) NOT NULL,
    old_value VARCHAR(1000),
    new_value VARCHAR(1000),
    occurred_at TIMESTAMPTZ NOT NULL,
    CONSTRAINT chk_ticket_history_event CHECK(event_type IN
        ('CREATED','UPDATED','ASSIGNED','STATUS_CHANGED','COMMENT_ADDED','DELETED'))
);
CREATE INDEX idx_ticket_history_ticket_time ON ticket_history(ticket_id, occurred_at, id);
CREATE INDEX idx_ticket_history_reference ON ticket_history(ticket_reference);
