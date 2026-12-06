CREATE TABLE rescore_bootstrap (
    marker_id SMALLINT PRIMARY KEY,
    schema_revision INTEGER NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT rescore_bootstrap_single_marker CHECK (marker_id = 1),
    CONSTRAINT rescore_bootstrap_revision_one CHECK (schema_revision = 1)
);

INSERT INTO rescore_bootstrap (marker_id, schema_revision) VALUES (1, 1);
