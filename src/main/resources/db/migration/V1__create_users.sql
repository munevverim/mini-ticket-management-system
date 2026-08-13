CREATE TABLE users
(
    id            BIGSERIAL PRIMARY KEY,

    name          VARCHAR(100) NOT NULL,
    surname       VARCHAR(100) NOT NULL,

    email         VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,

    role          VARCHAR(30) NOT NULL,

    created_at    TIMESTAMPTZ NOT NULL,
    updated_at    TIMESTAMPTZ NOT NULL,

    CONSTRAINT uk_users_email UNIQUE (email),

    CONSTRAINT chk_users_role
        CHECK (role IN ('USER', 'MANAGER', 'ADMIN'))
);