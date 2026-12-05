ALTER TABLE ci_findings
    DROP CONSTRAINT ci_finding_authoring_fields,
    ADD CONSTRAINT ci_finding_authoring_fields CHECK (
        (authoring_engagement_id IS NULL AND authoring_issuer IS NULL AND created_by IS NULL
            AND create_request_id IS NULL AND description IS NULL AND impact IS NULL
            AND remediation IS NULL AND status IS NULL AND revision IS NULL)
        OR
        (authoring_engagement_id IS NOT NULL AND authoring_issuer IS NOT NULL
            AND authoring_issuer ~ '^[A-Za-z0-9][A-Za-z0-9._:-]{0,79}$'
            AND created_by IS NOT NULL AND create_request_id IS NOT NULL
            AND description IS NOT NULL AND length(trim(description)) > 0
            AND impact IS NOT NULL AND length(trim(impact)) > 0
            AND remediation IS NOT NULL AND length(trim(remediation)) > 0
            AND status IS NOT NULL AND status IN ('DRAFT', 'IN_REVIEW', 'FINALIZED', 'WITHDRAWN')
            AND revision IS NOT NULL AND revision > 0)
    );

ALTER TABLE ci_findings ADD CONSTRAINT ci_finding_review_scope_unique
    UNIQUE (organization_id, client_id, finding_id, authoring_engagement_id, authoring_issuer);

CREATE TABLE ci_finding_review_audit (
    organization_id UUID NOT NULL,
    client_id UUID NOT NULL,
    finding_id UUID NOT NULL,
    engagement_id UUID NOT NULL,
    issuer_namespace VARCHAR(80) NOT NULL,
    revision BIGINT NOT NULL CHECK (revision > 1),
    actor_id UUID NOT NULL,
    prior_status VARCHAR(16) NOT NULL,
    result_status VARCHAR(16) NOT NULL,
    recorded_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (organization_id, client_id, finding_id, revision),
    FOREIGN KEY (organization_id, client_id, finding_id, engagement_id, issuer_namespace)
        REFERENCES ci_findings (organization_id, client_id, finding_id, authoring_engagement_id, authoring_issuer)
        ON DELETE RESTRICT,
    CHECK ((prior_status = 'DRAFT' AND result_status = 'IN_REVIEW')
        OR (prior_status = 'IN_REVIEW' AND result_status IN ('FINALIZED', 'WITHDRAWN')))
);
