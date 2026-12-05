CREATE TABLE ci_finding_references (
    organization_id UUID NOT NULL,
    client_id UUID NOT NULL,
    finding_id UUID NOT NULL,
    engagement_id UUID NOT NULL,
    issuer_namespace VARCHAR(80) NOT NULL,
    finding_revision BIGINT NOT NULL CHECK (finding_revision > 1),
    reference_type VARCHAR(5) NOT NULL CHECK (reference_type IN ('CVE', 'CWE', 'OWASP')),
    identifier VARCHAR(33) NOT NULL,
    source VARCHAR(16) GENERATED ALWAYS AS (CASE reference_type
        WHEN 'CVE' THEN 'CVE Program' WHEN 'CWE' THEN 'MITRE CWE' ELSE 'OWASP Top 10' END) STORED,
    link VARCHAR(128) NOT NULL CHECK (link LIKE 'https://%'),
    verified_on DATE NOT NULL,
    recorded_by UUID NOT NULL,
    PRIMARY KEY (organization_id, client_id, finding_id, reference_type, identifier),
    FOREIGN KEY (organization_id, client_id, finding_id, engagement_id, issuer_namespace)
        REFERENCES ci_findings (organization_id, client_id, finding_id, authoring_engagement_id, authoring_issuer)
        ON DELETE RESTRICT
);
