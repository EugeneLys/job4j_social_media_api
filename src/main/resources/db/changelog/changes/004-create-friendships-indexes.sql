--liquibase formatted sql

--changeset student:004
CREATE INDEX idx_first_user_friendships
    ON friendships (first_user_id, created_at DESC);

CREATE INDEX idx_second_user_friendships
    ON friendships (second_user_id, created_at DESC);

--rollback DROP INDEX idx_second_user_friendships;
--rollback DROP INDEX idx_first_user_friendships;
