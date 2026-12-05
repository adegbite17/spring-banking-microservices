CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE app_user (
    id                     UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email                  VARCHAR(254) NOT NULL,
    password_hash          VARCHAR(255) NOT NULL,
    full_name              VARCHAR(120) NOT NULL,
    phone_number           VARCHAR(20)  NOT NULL,
    role                   VARCHAR(20)  NOT NULL DEFAULT 'ROLE_CUSTOMER',
    enabled                BOOLEAN      NOT NULL DEFAULT TRUE,
    account_locked         BOOLEAN      NOT NULL DEFAULT FALSE,
    failed_login_attempts  INTEGER      NOT NULL DEFAULT 0,
    created_at             TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at             TIMESTAMPTZ  NOT NULL DEFAULT now(),
    CONSTRAINT uq_app_user_email UNIQUE (email),
    CONSTRAINT uq_app_user_phone_number UNIQUE (phone_number)
);


CREATE INDEX idx_app_user_email ON app_user (email);
