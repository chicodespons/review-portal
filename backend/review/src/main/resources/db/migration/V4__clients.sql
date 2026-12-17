CREATE TABLE clients
(
    id         UUID PRIMARY KEY,
    name       VARCHAR(200)             NOT NULL,
    email      VARCHAR(320)             NOT NULL UNIQUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE magic_link_tokens
(
    id         UUID PRIMARY KEY,
    client_id  UUID                     NOT NULL REFERENCES clients (id) ON DELETE CASCADE,
    token_hash VARCHAR(64)              NOT NULL UNIQUE,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    used_at    TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX idx_magic_link_tokens_client_id ON magic_link_tokens (client_id);