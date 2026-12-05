CREATE TABLE ci_organizations (
    organization_id UUID PRIMARY KEY
);

CREATE TABLE ci_clients (
    organization_id UUID NOT NULL,
    client_id UUID NOT NULL,
    PRIMARY KEY (organization_id, client_id),
    FOREIGN KEY (organization_id) REFERENCES ci_organizations (organization_id) ON DELETE RESTRICT
);

CREATE TABLE ci_engagements (
    organization_id UUID NOT NULL,
    client_id UUID NOT NULL,
    engagement_id UUID NOT NULL,
    PRIMARY KEY (organization_id, client_id, engagement_id),
    FOREIGN KEY (organization_id, client_id)
        REFERENCES ci_clients (organization_id, client_id) ON DELETE RESTRICT
);

CREATE TABLE ci_source_logs (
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
        REFERENCES ci_engagements (organization_id, client_id, engagement_id) ON DELETE RESTRICT,
    CONSTRAINT ci_valid_issuer_namespace CHECK (issuer_namespace ~ '^[A-Za-z0-9][A-Za-z0-9._:-]{0,79}$'),
    CONSTRAINT ci_valid_file_sha256 CHECK (file_sha256 ~ '^[0-9a-f]{64}$'),
    CONSTRAINT ci_bounded_raw_log CHECK (octet_length(raw_log::text) <= 2000000)
);

CREATE TABLE ci_findings (
    organization_id UUID NOT NULL,
    client_id UUID NOT NULL,
    finding_id UUID NOT NULL,
    title VARCHAR(256) NOT NULL,
    PRIMARY KEY (organization_id, client_id, finding_id),
    FOREIGN KEY (organization_id, client_id)
        REFERENCES ci_clients (organization_id, client_id) ON DELETE RESTRICT,
    CONSTRAINT ci_nonempty_title CHECK (length(trim(title)) > 0)
);

CREATE TABLE ci_finding_source_links (
    organization_id UUID NOT NULL,
    client_id UUID NOT NULL,
    finding_id UUID NOT NULL,
    engagement_id UUID NOT NULL,
    issuer_namespace VARCHAR(80) NOT NULL,
    source_log_id UUID NOT NULL,
    PRIMARY KEY (organization_id, client_id, finding_id, engagement_id, issuer_namespace, source_log_id),
    FOREIGN KEY (organization_id, client_id, finding_id)
        REFERENCES ci_findings (organization_id, client_id, finding_id) ON DELETE RESTRICT,
    FOREIGN KEY (organization_id, client_id, engagement_id, issuer_namespace, source_log_id)
        REFERENCES ci_source_logs (organization_id, client_id, engagement_id, issuer_namespace, source_log_id)
        ON DELETE RESTRICT
);

CREATE INDEX ci_source_link_reverse_idx ON ci_finding_source_links
    (organization_id, client_id, engagement_id, issuer_namespace, source_log_id);

CREATE FUNCTION ci_reject_source_mutation() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    RAISE EXCEPTION 'IMMUTABLE_SOURCE_LOG' USING ERRCODE = 'check_violation';
END;
$$;

CREATE TRIGGER ci_source_no_update_delete BEFORE UPDATE OR DELETE ON ci_source_logs
    FOR EACH ROW EXECUTE FUNCTION ci_reject_source_mutation();

CREATE TRIGGER ci_source_no_truncate BEFORE TRUNCATE ON ci_source_logs
    FOR EACH STATEMENT EXECUTE FUNCTION ci_reject_source_mutation();
