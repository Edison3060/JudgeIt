CREATE TABLE ci_evidence_dispositions (
    organization_id UUID NOT NULL,
    client_id UUID NOT NULL,
    engagement_id UUID NOT NULL,
    issuer_namespace VARCHAR(80) NOT NULL,
    source_log_id UUID NOT NULL,
    revision INTEGER NOT NULL CHECK (revision > 0),
    disposition VARCHAR(20) NOT NULL CHECK (
        disposition IN ('PENDING', 'REVIEWED', 'LINKED', 'NOT_ACTIONABLE')
    ),
    actor_id UUID NOT NULL,
    decided_at TIMESTAMPTZ NOT NULL DEFAULT clock_timestamp(),
    PRIMARY KEY (organization_id, client_id, engagement_id, issuer_namespace, source_log_id, revision),
    FOREIGN KEY (organization_id, client_id, engagement_id, issuer_namespace, source_log_id)
        REFERENCES ci_source_logs (organization_id, client_id, engagement_id, issuer_namespace, source_log_id)
        ON DELETE RESTRICT
);
