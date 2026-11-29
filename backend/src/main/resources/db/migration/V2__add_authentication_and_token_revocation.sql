UPDATE app_user
SET role = CASE role
    WHEN 'USER' THEN 'COMMUNITY_MEMBER'
    WHEN 'FACILITATOR' THEN 'VOLUNTEER'
    ELSE role
END;

ALTER TABLE app_user ADD COLUMN password_hash VARCHAR(60);
ALTER TABLE app_user ADD COLUMN token_version INTEGER NOT NULL DEFAULT 0;

ALTER TABLE app_user
    ADD CONSTRAINT ck_app_user_role
    CHECK (role IN ('ADMIN', 'COMMUNITY_MEMBER', 'VOLUNTEER'));

CREATE TABLE revoked_token (
    token_id UUID PRIMARY KEY,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    revoked_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_revoked_token_expires_at ON revoked_token(expires_at);
