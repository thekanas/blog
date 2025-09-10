-- liquibase formatted sql

-- changeset developer:2
CREATE TABLE IF NOT EXISTS post_audit_log (
                                id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
                                post_id UUID NOT NULL,
                                action VARCHAR(10) NOT NULL,
                                old_title TEXT,
                                new_title TEXT,
                                changed_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_post_audit_log_post_id ON post_audit_log(post_id);
CREATE INDEX IF NOT EXISTS idx_post_audit_log_changed_at ON post_audit_log(changed_at);