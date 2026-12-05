ALTER TABLE ci_findings
    ADD COLUMN authoring_engagement_id UUID,
    ADD COLUMN authoring_issuer VARCHAR(80),
    ADD COLUMN created_by UUID,
    ADD COLUMN create_request_id UUID,
    ADD COLUMN description VARCHAR(8000),
    ADD COLUMN impact VARCHAR(4000),
    ADD COLUMN remediation VARCHAR(8000),
    ADD COLUMN status VARCHAR(16),
    ADD COLUMN revision BIGINT,
    ADD CONSTRAINT ci_authoring_engagement_fk
        FOREIGN KEY (organization_id, client_id, authoring_engagement_id)
        REFERENCES ci_engagements (organization_id, client_id, engagement_id) ON DELETE RESTRICT,
    ADD CONSTRAINT ci_finding_create_request UNIQUE
        (organization_id, client_id, authoring_engagement_id, authoring_issuer, created_by, create_request_id),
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
            AND status IS NOT NULL AND status = 'DRAFT'
            AND revision IS NOT NULL AND revision > 0)
    );

CREATE INDEX ci_findings_authoring_scope_idx ON ci_findings
    (organization_id, client_id, authoring_engagement_id, authoring_issuer, finding_id);
