-- V1__create_users.sql
-- Flyway naming rule: V{number}__{description}.sql
-- The double underscore __ is REQUIRED

CREATE TABLE users (
    id            BIGSERIAL PRIMARY KEY,
    email         VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role          VARCHAR(20)  NOT NULL
                  CHECK (role IN ('PATIENT', 'DOCTOR', 'ADMIN')),
    is_active     BOOLEAN      NOT NULL DEFAULT true,
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

-- Index for login queries (we search by email on every login)
CREATE INDEX idx_users_email ON users(email);