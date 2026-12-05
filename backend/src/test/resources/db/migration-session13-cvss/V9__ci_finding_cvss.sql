CREATE TABLE ci_finding_cvss (
    organization_id UUID NOT NULL,
    client_id UUID NOT NULL,
    finding_id UUID NOT NULL,
    engagement_id UUID NOT NULL,
    issuer_namespace VARCHAR(80) NOT NULL,
    finding_revision BIGINT NOT NULL CHECK (finding_revision > 1),
    standard_version VARCHAR(8) NOT NULL CHECK (standard_version = '4.0'),
    vector VARCHAR(256) NOT NULL CHECK (vector LIKE 'CVSS:4.0/%'),
    nomenclature VARCHAR(3) NOT NULL CHECK (nomenclature IN ('B', 'BT', 'BE', 'BTE')),
    base_score NUMERIC(3,1) NOT NULL CHECK (base_score BETWEEN 0 AND 10),
    score NUMERIC(3,1) NOT NULL CHECK (score BETWEEN 0 AND 10),
    engine VARCHAR(128) NOT NULL CHECK (length(trim(engine)) > 0),
    scored_by UUID NOT NULL,
    recorded_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (organization_id, client_id, finding_id, finding_revision),
    FOREIGN KEY (organization_id, client_id, finding_id, engagement_id, issuer_namespace)
        REFERENCES ci_findings (organization_id, client_id, finding_id, authoring_engagement_id, authoring_issuer)
        ON DELETE RESTRICT,
    CHECK (nomenclature <> 'B' OR base_score = score)
);
