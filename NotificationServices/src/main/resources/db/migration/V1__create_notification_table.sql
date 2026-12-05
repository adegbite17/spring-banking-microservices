CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE notification (
                              id          UUID            PRIMARY KEY DEFAULT gen_random_uuid(),
                              user_id     UUID            NOT NULL,
                              type        VARCHAR(50)     NOT NULL,
                              channel     VARCHAR(20)     NOT NULL,
                              subject     VARCHAR(255)    NOT NULL,
                              body        TEXT            NOT NULL,
                              read        BOOLEAN         NOT NULL DEFAULT false,
                              created_at  TIMESTAMPTZ     NOT NULL DEFAULT now()
);

CREATE INDEX idx_notification_user_id ON notification (user_id);
