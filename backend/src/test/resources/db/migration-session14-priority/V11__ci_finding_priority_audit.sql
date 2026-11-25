CREATE TABLE ci_finding_priority_audit (
    organization_id UUID NOT NULL,
    client_id UUID NOT NULL,
    finding_id UUID NOT NULL,
    engagement_id UUID NOT NULL,
    issuer_namespace VARCHAR(80) NOT NULL,
    finding_revision BIGINT NOT NULL CHECK (finding_revision > 1),
    prior_priority VARCHAR(8) CHECK (prior_priority IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),
    priority VARCHAR(8) NOT NULL CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),
    rationale VARCHAR(1000) NOT NULL CHECK (length(trim(rationale)) > 0),
    recorded_by UUID NOT NULL,
    recorded_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (organization_id, client_id, finding_id, finding_revision),
    FOREIGN KEY (organization_id, client_id, finding_id, engagement_id, issuer_namespace)
        REFERENCES ci_findings (organization_id, client_id, finding_id, authoring_engagement_id, authoring_issuer)
        ON DELETE RESTRICT,
    CHECK (prior_priority IS DISTINCT FROM priority)
);
