CREATE TABLE roles
(
    id          BIGSERIAL PRIMARY KEY,
    name        VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(200),
    is_default  BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE role_permissions
(
    role_id    BIGINT NOT NULL REFERENCES roles (id) ON DELETE CASCADE,
    permission VARCHAR(50) NOT NULL,
    PRIMARY KEY (role_id, permission)
);

-- Exactly one role is the default assigned to a self-registered user.
CREATE UNIQUE INDEX uk_roles_single_default ON roles (is_default) WHERE is_default = TRUE;

INSERT INTO roles (name, description, is_default) VALUES
    ('USER', 'Standart kullanıcı', TRUE),
    ('MANAGER', 'Destek yöneticisi', FALSE),
    ('ADMIN', 'Sistem yöneticisi', FALSE);

INSERT INTO role_permissions (role_id, permission)
SELECT r.id, p.permission FROM roles r, (VALUES
    ('TICKET_ASSIGN'), ('TICKET_VIEW_ANY'), ('TICKET_STATUS_CHANGE_ANY'), ('TICKET_REOPEN_ANY'),
    ('SUBTASK_ASSIGN'), ('SUBTASK_MANAGE_ANY'),
    ('USER_VIEW'), ('REPORT_VIEW'), ('SLA_VIEW')
) AS p(permission)
WHERE r.name = 'MANAGER';

INSERT INTO role_permissions (role_id, permission)
SELECT r.id, p.permission FROM roles r, (VALUES
    ('TICKET_ASSIGN'), ('TICKET_VIEW_ANY'), ('TICKET_UPDATE_ANY'), ('TICKET_DELETE_ANY'),
    ('TICKET_STATUS_CHANGE_ANY'), ('TICKET_REOPEN_ANY'),
    ('SUBTASK_ASSIGN'), ('SUBTASK_MANAGE_ANY'),
    ('USER_VIEW'), ('USER_MANAGE_ROLE'),
    ('REPORT_VIEW'), ('SLA_VIEW'), ('SLA_POLICY_MANAGE'), ('SLA_CALENDAR_MANAGE'),
    ('TICKET_CATEGORY_MANAGE'), ('ROLE_MANAGE')
) AS p(permission)
WHERE r.name = 'ADMIN';

ALTER TABLE users ADD COLUMN role_id BIGINT REFERENCES roles (id);
UPDATE users u SET role_id = r.id FROM roles r WHERE r.name = u.role;
ALTER TABLE users ALTER COLUMN role_id SET NOT NULL;
ALTER TABLE users DROP CONSTRAINT chk_users_role;
ALTER TABLE users DROP COLUMN role;

CREATE INDEX idx_users_role ON users (role_id);
