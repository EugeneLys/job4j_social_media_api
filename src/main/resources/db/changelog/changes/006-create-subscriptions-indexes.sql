--liquibase formatted sql

--changeset student:006
CREATE INDEX idx_follower
    ON subscriptions (follower_id, created_at DESC);

CREATE INDEX idx_followed
    ON subscriptions (followed_id, created_at DESC);

--rollback DROP INDEX idx_followed;
--rollback DROP INDEX idx_follower;
