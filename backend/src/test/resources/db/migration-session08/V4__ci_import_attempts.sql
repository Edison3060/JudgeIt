CREATE TABLE ci_import_attempts (
    event_id UUID PRIMARY KEY,
    batch_id UUID NOT NULL REFERENCES ci_import_batches (batch_id) ON DELETE RESTRICT,
    actor_id UUID NOT NULL,
    attempted_at TIMESTAMPTZ NOT NULL,
    new_count INTEGER NOT NULL CHECK (new_count >= 0),
    reused_count INTEGER NOT NULL CHECK (reused_count >= 0),
    repeated_file BOOLEAN NOT NULL,
    CHECK (NOT repeated_file OR new_count = 0)
);

CREATE INDEX ci_import_attempts_by_batch ON ci_import_attempts (batch_id);

CREATE TRIGGER ci_attempt_no_update_delete BEFORE UPDATE OR DELETE ON ci_import_attempts
    FOR EACH ROW EXECUTE FUNCTION ci_reject_source_mutation();
CREATE TRIGGER ci_attempt_no_truncate BEFORE TRUNCATE ON ci_import_attempts
    FOR EACH STATEMENT EXECUTE FUNCTION ci_reject_source_mutation();
