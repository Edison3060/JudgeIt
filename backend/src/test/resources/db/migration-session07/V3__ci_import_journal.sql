CREATE TABLE ci_import_batches (
    batch_id UUID PRIMARY KEY,
    organization_id UUID NOT NULL,
    client_id UUID NOT NULL,
    engagement_id UUID NOT NULL,
    issuer_namespace VARCHAR(80) NOT NULL,
    source_app VARCHAR(20) NOT NULL,
    source_engagement_id BIGINT NOT NULL,
    file_sha256 CHAR(64) NOT NULL,
    selected_count INTEGER NOT NULL,
    omitted_count INTEGER NOT NULL,
    imported_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (organization_id, client_id, engagement_id)
        REFERENCES ci_engagements (organization_id, client_id, engagement_id) ON DELETE RESTRICT,
    CONSTRAINT ci_batch_issuer CHECK (issuer_namespace ~ '^[A-Za-z0-9][A-Za-z0-9._:-]{0,79}$'),
    CONSTRAINT ci_batch_source CHECK (source_app = 'RESEARCH'),
    CONSTRAINT ci_batch_engagement CHECK (source_engagement_id > 0),
    CONSTRAINT ci_batch_sha CHECK (file_sha256 ~ '^[0-9a-f]{64}$'),
    CONSTRAINT ci_batch_counts CHECK (selected_count >= 0 AND omitted_count >= 0),
    UNIQUE (batch_id, organization_id, client_id, engagement_id, issuer_namespace),
    UNIQUE (file_sha256)
);

CREATE TABLE ci_import_source_digests (
    organization_id UUID NOT NULL,
    client_id UUID NOT NULL,
    engagement_id UUID NOT NULL,
    issuer_namespace VARCHAR(80) NOT NULL,
    source_log_id UUID NOT NULL,
    log_sha256 CHAR(64) NOT NULL,
    PRIMARY KEY (organization_id, client_id, engagement_id, issuer_namespace, source_log_id),
    FOREIGN KEY (organization_id, client_id, engagement_id, issuer_namespace, source_log_id)
        REFERENCES ci_source_logs (organization_id, client_id, engagement_id, issuer_namespace, source_log_id)
        ON DELETE RESTRICT,
    CONSTRAINT ci_log_sha CHECK (log_sha256 ~ '^[0-9a-f]{64}$')
);

CREATE TABLE ci_import_batch_sources (
    batch_id UUID NOT NULL,
    organization_id UUID NOT NULL,
    client_id UUID NOT NULL,
    engagement_id UUID NOT NULL,
    issuer_namespace VARCHAR(80) NOT NULL,
    source_log_id UUID NOT NULL,
    PRIMARY KEY (batch_id, source_log_id),
    FOREIGN KEY (batch_id, organization_id, client_id, engagement_id, issuer_namespace)
        REFERENCES ci_import_batches (batch_id, organization_id, client_id, engagement_id, issuer_namespace)
        ON DELETE RESTRICT,
    FOREIGN KEY (organization_id, client_id, engagement_id, issuer_namespace, source_log_id)
        REFERENCES ci_import_source_digests
            (organization_id, client_id, engagement_id, issuer_namespace, source_log_id)
        ON DELETE RESTRICT
);

CREATE TRIGGER ci_batch_no_update_delete BEFORE UPDATE OR DELETE ON ci_import_batches
    FOR EACH ROW EXECUTE FUNCTION ci_reject_source_mutation();
CREATE TRIGGER ci_batch_no_truncate BEFORE TRUNCATE ON ci_import_batches
    FOR EACH STATEMENT EXECUTE FUNCTION ci_reject_source_mutation();

CREATE TRIGGER ci_digest_no_update_delete BEFORE UPDATE OR DELETE ON ci_import_source_digests
    FOR EACH ROW EXECUTE FUNCTION ci_reject_source_mutation();
CREATE TRIGGER ci_digest_no_truncate BEFORE TRUNCATE ON ci_import_source_digests
    FOR EACH STATEMENT EXECUTE FUNCTION ci_reject_source_mutation();

CREATE TRIGGER ci_batch_sources_no_update_delete BEFORE UPDATE OR DELETE ON ci_import_batch_sources
    FOR EACH ROW EXECUTE FUNCTION ci_reject_source_mutation();
CREATE TRIGGER ci_batch_sources_no_truncate BEFORE TRUNCATE ON ci_import_batch_sources
    FOR EACH STATEMENT EXECUTE FUNCTION ci_reject_source_mutation();
