-- Accounts belong to authdb. Student ids are checked over HTTP when creating a user.
CREATE TABLE users (
    id            BIGSERIAL    PRIMARY KEY,
    username      VARCHAR(80)  NOT NULL UNIQUE,
    password_hash VARCHAR(60)  NOT NULL,
    full_name     VARCHAR(160) NOT NULL,
    role          VARCHAR(10)  NOT NULL,
    enabled       BOOLEAN      NOT NULL DEFAULT TRUE,
    student_id    BIGINT,
    CONSTRAINT ck_username_lowercase CHECK (username = lower(username)),
    CONSTRAINT ck_role_student CHECK (
        (role = 'TEACHER' AND student_id IS NULL) OR
        (role = 'STUDENT' AND student_id IS NOT NULL AND student_id > 0)
    )
);

-- Only the random token id is kept after logout, until the token expires.
CREATE TABLE revoked_tokens (
    token_id   UUID PRIMARY KEY,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_revoked_tokens_expiry ON revoked_tokens (expires_at);

-- The student ids follow the insert order in grades-service V2__seed_demo_data.sql.
INSERT INTO users (username, password_hash, full_name, role, student_id) VALUES
    ('teacher',  '$2a$10$ZCKKgMnQgNXxY8UnvKyNju3ngAWzZJygeoDbz9gGvC3y5081rKnai', 'Ioan Badarinza',    'TEACHER', NULL),
    ('catalina', '$2a$10$5dBJY8IRBGoxtP/1siXG1uKA.nOZN8rhTOPr04CENJBBHLwNdAh0C', 'Catalina Ungurean', 'STUDENT', 1),
    ('andrei',   '$2a$10$3Bgha.IowRh3MmCphkIq..h6DAUeWlznAQe2iVODhczuiBaJHdKQy', 'Andrei Popescu',    'STUDENT', 2),
    ('maria',    '$2a$10$JxlgKxxS7ubbiMguWl9ppOq5B/WmIZ535ek4IOeWqCmmvEgJ7t6ka', 'Maria Ionescu',     'STUDENT', 3),
    ('radu',     '$2a$10$suHWurgy9nyDQBvoHtTeOeIRmupl/KBa1l44EZj01MuhRe2l5zuMi', 'Radu Dumitru',      'STUDENT', 4),
    ('elena',    '$2a$10$VJNs0qT6sVAtLDTQi9ZZuOXMEK4v8iEB8HlZ/8PrbGpt0DTuZvqUa', 'Elena Marin',       'STUDENT', 5);
