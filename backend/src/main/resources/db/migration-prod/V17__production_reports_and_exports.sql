CREATE TABLE reports (
    report_id UUID PRIMARY KEY,
    organization_id UUID NOT NULL,
    client_id UUID NOT NULL,
    engagement_id UUID NOT NULL,
    issuer_namespace VARCHAR(80) NOT NULL
        CHECK (issuer_namespace ~ '^[A-Za-z0-9][A-Za-z0-9._:-]{0,79}$'),
    title VARCHAR(200) NOT NULL CHECK (length(trim(title)) > 0),
    status VARCHAR(16) NOT NULL DEFAULT 'DRAFT' CHECK (status IN ('DRAFT', 'APPROVED')),
    finding_count INTEGER NOT NULL CHECK (finding_count >= 0),
    content_sha256 CHAR(64) NOT NULL CHECK (content_sha256 ~ '^[0-9a-f]{64}$'),
    pdf_bytes BYTEA NOT NULL,
    created_by UUID NOT NULL,
    approved_by UUID,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    approved_at TIMESTAMPTZ,
    FOREIGN KEY (organization_id, client_id, engagement_id)
        REFERENCES engagements (organization_id, client_id, engagement_id) ON DELETE RESTRICT
);

CREATE INDEX reports_scope_created_idx ON reports
    (organization_id, client_id, engagement_id, created_at DESC);

CREATE TABLE remediation_exports (
    export_id UUID PRIMARY KEY,
    organization_id UUID NOT NULL,
    client_id UUID NOT NULL,
    engagement_id UUID NOT NULL,
    issuer_namespace VARCHAR(80) NOT NULL
        CHECK (issuer_namespace ~ '^[A-Za-z0-9][A-Za-z0-9._:-]{0,79}$'),
    schema_version VARCHAR(40) NOT NULL CHECK (schema_version = 'rescore-remediation/1'),
    task_count INTEGER NOT NULL CHECK (task_count >= 0),
    payload_sha256 CHAR(64) NOT NULL CHECK (payload_sha256 ~ '^[0-9a-f]{64}$'),
    payload_json JSONB NOT NULL,
    exported_by UUID NOT NULL,
    exported_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (organization_id, client_id, engagement_id)
        REFERENCES engagements (organization_id, client_id, engagement_id) ON DELETE RESTRICT
);

CREATE INDEX remediation_exports_scope_idx ON remediation_exports
    (organization_id, client_id, engagement_id, exported_at DESC);
