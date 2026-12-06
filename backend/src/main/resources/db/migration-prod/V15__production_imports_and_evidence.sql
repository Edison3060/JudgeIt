CREATE FUNCTION rescore_reject_source_mutation() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    RAISE EXCEPTION 'IMMUTABLE_SOURCE_LOG' USING ERRCODE = 'check_violation';
END;
$$;

CREATE TABLE source_logs (
    organization_id UUID NOT NULL,
    client_id UUID NOT NULL,
    engagement_id UUID NOT NULL,
    issuer_namespace VARCHAR(80) NOT NULL,
    source_log_id UUID NOT NULL,
    raw_log JSONB NOT NULL,
    file_sha256 CHAR(64) NOT NULL,
    imported_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (organization_id, client_id, engagement_id, issuer_namespace, source_log_id),
    FOREIGN KEY (organization_id, client_id, engagement_id)
        REFERENCES engagements (organization_id, client_id, engagement_id) ON DELETE RESTRICT,
    CONSTRAINT valid_issuer_namespace CHECK (issuer_namespace ~ '^[A-Za-z0-9][A-Za-z0-9._:-]{0,79}$'),
    CONSTRAINT valid_file_sha256 CHECK (file_sha256 ~ '^[0-9a-f]{64}$'),
    CONSTRAINT bounded_raw_log CHECK (octet_length(raw_log::text) <= 2000000)
);

CREATE TABLE import_batches (
    batch_id UUID PRIMARY KEY,
    organization_id UUID NOT NULL,
    client_id UUID NOT NULL,
    engagement_id UUID NOT NULL,
    issuer_namespace VARCHAR(80) NOT NULL
        CHECK (issuer_namespace ~ '^[A-Za-z0-9][A-Za-z0-9._:-]{0,79}$'),
    source_app VARCHAR(20) NOT NULL CHECK (source_app = 'RESEARCH'),
    source_engagement_id BIGINT NOT NULL CHECK (source_engagement_id > 0),
    source_filename VARCHAR(255) NOT NULL CHECK (length(trim(source_filename)) > 0),
    file_sha256 CHAR(64) NOT NULL CHECK (file_sha256 ~ '^[0-9a-f]{64}$'),
    selected_count INTEGER NOT NULL CHECK (selected_count >= 0),
    omitted_count INTEGER NOT NULL CHECK (omitted_count >= 0),
    imported_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (organization_id, client_id, engagement_id)
        REFERENCES engagements (organization_id, client_id, engagement_id) ON DELETE RESTRICT,
    UNIQUE (batch_id, organization_id, client_id, engagement_id, issuer_namespace),
    UNIQUE (organization_id, client_id, engagement_id, issuer_namespace, file_sha256)
);

CREATE TABLE import_source_digests (
    organization_id UUID NOT NULL,
    client_id UUID NOT NULL,
    engagement_id UUID NOT NULL,
    issuer_namespace VARCHAR(80) NOT NULL,
    source_log_id UUID NOT NULL,
    log_sha256 CHAR(64) NOT NULL CHECK (log_sha256 ~ '^[0-9a-f]{64}$'),
    PRIMARY KEY (organization_id, client_id, engagement_id, issuer_namespace, source_log_id),
    FOREIGN KEY (organization_id, client_id, engagement_id, issuer_namespace, source_log_id)
        REFERENCES source_logs (organization_id, client_id, engagement_id, issuer_namespace, source_log_id)
        ON DELETE RESTRICT
);

CREATE TABLE import_batch_sources (
    batch_id UUID NOT NULL,
    organization_id UUID NOT NULL,
    client_id UUID NOT NULL,
    engagement_id UUID NOT NULL,
    issuer_namespace VARCHAR(80) NOT NULL,
    source_log_id UUID NOT NULL,
    PRIMARY KEY (batch_id, source_log_id),
    FOREIGN KEY (batch_id, organization_id, client_id, engagement_id, issuer_namespace)
        REFERENCES import_batches (batch_id, organization_id, client_id, engagement_id, issuer_namespace)
        ON DELETE RESTRICT,
    FOREIGN KEY (organization_id, client_id, engagement_id, issuer_namespace, source_log_id)
        REFERENCES import_source_digests
            (organization_id, client_id, engagement_id, issuer_namespace, source_log_id)
        ON DELETE RESTRICT
);

CREATE TABLE import_attempts (
    event_id UUID PRIMARY KEY,
    batch_id UUID NOT NULL REFERENCES import_batches (batch_id) ON DELETE RESTRICT,
    actor_id UUID NOT NULL,
    attempted_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    new_count INTEGER NOT NULL CHECK (new_count >= 0),
    reused_count INTEGER NOT NULL CHECK (reused_count >= 0),
    repeated_file BOOLEAN NOT NULL,
    CHECK (NOT repeated_file OR new_count = 0)
);

CREATE INDEX import_attempts_by_batch ON import_attempts (batch_id);

CREATE TABLE evidence_dispositions (
    organization_id UUID NOT NULL,
    client_id UUID NOT NULL,
    engagement_id UUID NOT NULL,
    issuer_namespace VARCHAR(80) NOT NULL,
    source_log_id UUID NOT NULL,
    revision INTEGER NOT NULL CHECK (revision > 0),
    disposition VARCHAR(20) NOT NULL
        CHECK (disposition IN ('PENDING', 'REVIEWED', 'LINKED', 'NOT_ACTIONABLE')),
    actor_id UUID NOT NULL,
    decided_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (organization_id, client_id, engagement_id, issuer_namespace, source_log_id, revision),
    FOREIGN KEY (organization_id, client_id, engagement_id, issuer_namespace, source_log_id)
        REFERENCES source_logs (organization_id, client_id, engagement_id, issuer_namespace, source_log_id)
        ON DELETE RESTRICT
);

CREATE TRIGGER source_logs_no_update_delete BEFORE UPDATE OR DELETE ON source_logs
    FOR EACH ROW EXECUTE FUNCTION rescore_reject_source_mutation();
CREATE TRIGGER source_logs_no_truncate BEFORE TRUNCATE ON source_logs
    FOR EACH STATEMENT EXECUTE FUNCTION rescore_reject_source_mutation();

CREATE TRIGGER import_batches_no_update_delete BEFORE UPDATE OR DELETE ON import_batches
    FOR EACH ROW EXECUTE FUNCTION rescore_reject_source_mutation();
CREATE TRIGGER import_batches_no_truncate BEFORE TRUNCATE ON import_batches
    FOR EACH STATEMENT EXECUTE FUNCTION rescore_reject_source_mutation();

CREATE TRIGGER import_source_digests_no_update_delete BEFORE UPDATE OR DELETE ON import_source_digests
    FOR EACH ROW EXECUTE FUNCTION rescore_reject_source_mutation();
CREATE TRIGGER import_source_digests_no_truncate BEFORE TRUNCATE ON import_source_digests
    FOR EACH STATEMENT EXECUTE FUNCTION rescore_reject_source_mutation();

CREATE TRIGGER import_batch_sources_no_update_delete BEFORE UPDATE OR DELETE ON import_batch_sources
    FOR EACH ROW EXECUTE FUNCTION rescore_reject_source_mutation();
CREATE TRIGGER import_batch_sources_no_truncate BEFORE TRUNCATE ON import_batch_sources
    FOR EACH STATEMENT EXECUTE FUNCTION rescore_reject_source_mutation();

CREATE TRIGGER import_attempts_no_update_delete BEFORE UPDATE OR DELETE ON import_attempts
    FOR EACH ROW EXECUTE FUNCTION rescore_reject_source_mutation();
CREATE TRIGGER import_attempts_no_truncate BEFORE TRUNCATE ON import_attempts
    FOR EACH STATEMENT EXECUTE FUNCTION rescore_reject_source_mutation();
