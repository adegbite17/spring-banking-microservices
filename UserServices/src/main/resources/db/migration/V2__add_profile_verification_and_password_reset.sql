ALTER TABLE app_user ADD COLUMN IF NOT EXISTS username VARCHAR(50);
ALTER TABLE app_user ADD COLUMN IF NOT EXISTS address VARCHAR(900);
ALTER TABLE app_user ADD COLUMN IF NOT EXISTS date_of_birth DATE;
ALTER TABLE app_user ADD COLUMN IF NOT EXISTS email_verified BOOLEAN NOT NULL DEFAULT FALSE;
ALTER TABLE app_user ADD COLUMN IF NOT EXISTS email_verification_code_hash VARCHAR(255);
ALTER TABLE app_user ADD COLUMN IF NOT EXISTS email_verification_code_expires_at TIMESTAMPTZ;
ALTER TABLE app_user ADD COLUMN IF NOT EXISTS password_reset_code_hash VARCHAR(255);
ALTER TABLE app_user ADD COLUMN IF NOT EXISTS password_reset_code_expires_at TIMESTAMPTZ;

CREATE UNIQUE INDEX IF NOT EXISTS uq_app_user_username ON app_user (username);