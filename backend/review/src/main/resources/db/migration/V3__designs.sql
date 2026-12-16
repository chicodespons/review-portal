CREATE TABLE designs
(
    id                UUID PRIMARY KEY,
    project_id        UUID                     NOT NULL REFERENCES projects (id),
    title             VARCHAR(200)             NOT NULL,
    original_filename VARCHAR(255)             NOT NULL,
    content_type      VARCHAR(100)             NOT NULL,
    size_bytes        BIGINT                   NOT NULL,
    storage_key       VARCHAR(100)             NOT NULL UNIQUE,
    uploaded_at       TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE INDEX designs_project_id_idx ON designs (project_id);