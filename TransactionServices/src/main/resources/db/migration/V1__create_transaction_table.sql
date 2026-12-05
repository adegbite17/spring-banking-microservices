CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE transaction (
                             id                  UUID            PRIMARY KEY DEFAULT gen_random_uuid(),
                             type                VARCHAR(20)     NOT NULL,
                             status              VARCHAR(20)     NOT NULL DEFAULT 'COMPLETED',
                             source_account_id   UUID,
                             target_account_id   UUID,
                             amount              NUMERIC(19,4)   NOT NULL,
                             currency            VARCHAR(3)      NOT NULL,
                             description         VARCHAR(255),
                             created_at          TIMESTAMPTZ     NOT NULL DEFAULT now()
);

CREATE INDEX idx_transaction_source_account_id ON transaction (source_account_id);
CREATE INDEX idx_transaction_target_account_id ON transaction (target_account_id);
