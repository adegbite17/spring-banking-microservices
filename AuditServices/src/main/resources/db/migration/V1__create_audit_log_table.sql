CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE audit_log (
                           id          UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
                           event_type  VARCHAR(50) NOT NULL,
                           source      VARCHAR(20) NOT NULL,
                           user_id     UUID,
                           payload     TEXT        NOT NULL,
                           created_at  TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_audit_log_user_id   ON audit_log (user_id);
CREATE INDEX idx_audit_log_event_type ON audit_log (event_type);
CREATE INDEX idx_audit_log_created_at ON audit_log (created_at DESC);
