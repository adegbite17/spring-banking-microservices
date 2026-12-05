CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE account (
                         id             UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
                         user_id        UUID         NOT NULL,
                         account_number VARCHAR(20)  NOT NULL,
                         type           VARCHAR(20)  NOT NULL,
                         status         VARCHAR(20)  NOT NULL DEFAULT 'ACTIVE',
                         balance        NUMERIC(19,4) NOT NULL DEFAULT 0,
                         currency       VARCHAR(3)   NOT NULL DEFAULT 'USD',
                         created_at     TIMESTAMPTZ  NOT NULL DEFAULT now(),
                         updated_at     TIMESTAMPTZ  NOT NULL DEFAULT now(),
                         CONSTRAINT uq_account_number UNIQUE (account_number)
);

CREATE INDEX idx_account_user_id ON account (user_id);
