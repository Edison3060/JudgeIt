CREATE TABLE findings (
    organization_id UUID NOT NULL,
    client_id UUID NOT NULL,
    finding_id UUID NOT NULL,
    engagement_id UUID NOT NULL,
    issuer_namespace VARCHAR(80) NOT NULL
        CHECK (issuer_namespace ~ '^[A-Za-z0-9][A-Za-z0-9._:-]{0,79}$'),
    title VARCHAR(256) NOT NULL CHECK (length(trim(title)) > 0),
    asset_ref VARCHAR(120) NOT NULL DEFAULT 'unspecified' CHECK (length(trim(asset_ref)) > 0),
    description VARCHAR(8000) NOT NULL CHECK (length(trim(description)) > 0),
    impact VARCHAR(4000) NOT NULL CHECK (length(trim(impact)) > 0),
    remediation VARCHAR(8000) NOT NULL CHECK (length(trim(remediation)) > 0),
    status VARCHAR(16) NOT NULL DEFAULT 'DRAFT'
        CHECK (status IN ('DRAFT', 'IN_REVIEW', 'FINALIZED', 'WITHDRAWN')),
    revision BIGINT NOT NULL DEFAULT 1 CHECK (revision > 0),
    priority VARCHAR(8) CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),
    priority_rationale VARCHAR(1000),
    created_by UUID NOT NULL,
    create_request_id UUID,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (organization_id, client_id, finding_id),
    FOREIGN KEY (organization_id, client_id, engagement_id)
        REFERENCES engagements (organization_id, client_id, engagement_id) ON DELETE RESTRICT,
    UNIQUE (organization_id, client_id, finding_id, engagement_id, issuer_namespace),
    UNIQUE (organization_id, client_id, engagement_id, issuer_namespace, created_by, create_request_id)
);

CREATE INDEX findings_scope_idx ON findings
    (organization_id, client_id, engagement_id, issuer_namespace, finding_id);

CREATE TABLE finding_source_links (
    organization_id UUID NOT NULL,
    client_id UUID NOT NULL,
    finding_id UUID NOT NULL,
    engagement_id UUID NOT NULL,
    issuer_namespace VARCHAR(80) NOT NULL,
    source_log_id UUID NOT NULL,
    PRIMARY KEY (organization_id, client_id, finding_id, engagement_id, issuer_namespace, source_log_id),
    FOREIGN KEY (organization_id, client_id, finding_id, engagement_id, issuer_namespace)
        REFERENCES findings (organization_id, client_id, finding_id, engagement_id, issuer_namespace)
        ON DELETE RESTRICT,
    FOREIGN KEY (organization_id, client_id, engagement_id, issuer_namespace, source_log_id)
        REFERENCES source_logs (organization_id, client_id, engagement_id, issuer_namespace, source_log_id)
        ON DELETE RESTRICT
);

CREATE INDEX finding_source_links_reverse_idx ON finding_source_links
    (organization_id, client_id, engagement_id, issuer_namespace, source_log_id);

CREATE TABLE finding_review_audit (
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
        REFERENCES findings (organization_id, client_id, finding_id, engagement_id, issuer_namespace)
        ON DELETE RESTRICT,
    CHECK ((prior_status = 'DRAFT' AND result_status = 'IN_REVIEW')
        OR (prior_status = 'IN_REVIEW' AND result_status IN ('DRAFT', 'FINALIZED', 'WITHDRAWN')))
);

CREATE TABLE finding_cvss (
    organization_id UUID NOT NULL,
    client_id UUID NOT NULL,
    finding_id UUID NOT NULL,
    engagement_id UUID NOT NULL,
    issuer_namespace VARCHAR(80) NOT NULL,
    finding_revision BIGINT NOT NULL CHECK (finding_revision >= 1),
    standard_version VARCHAR(8) NOT NULL CHECK (standard_version = '4.0'),
    vector VARCHAR(256) NOT NULL CHECK (vector LIKE 'CVSS:4.0/%'),
    nomenclature VARCHAR(3) NOT NULL CHECK (nomenclature IN ('B', 'BT', 'BE', 'BTE')),
    base_score NUMERIC(3,1) NOT NULL CHECK (base_score BETWEEN 0 AND 10),
    score NUMERIC(3,1) NOT NULL CHECK (score BETWEEN 0 AND 10),
    severity VARCHAR(16) NOT NULL CHECK (severity IN ('NONE', 'LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),
    engine VARCHAR(128) NOT NULL CHECK (length(trim(engine)) > 0),
    scored_by UUID NOT NULL,
    recorded_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (organization_id, client_id, finding_id, finding_revision),
    FOREIGN KEY (organization_id, client_id, finding_id, engagement_id, issuer_namespace)
        REFERENCES findings (organization_id, client_id, finding_id, engagement_id, issuer_namespace)
        ON DELETE RESTRICT,
    CHECK (nomenclature <> 'B' OR base_score = score)
);

CREATE TABLE finding_references (
    organization_id UUID NOT NULL,
    client_id UUID NOT NULL,
    finding_id UUID NOT NULL,
    engagement_id UUID NOT NULL,
    issuer_namespace VARCHAR(80) NOT NULL,
    finding_revision BIGINT NOT NULL CHECK (finding_revision >= 1),
    reference_type VARCHAR(5) NOT NULL CHECK (reference_type IN ('CVE', 'CWE', 'OWASP')),
    identifier VARCHAR(33) NOT NULL CHECK (length(trim(identifier)) > 0),
    source VARCHAR(16) GENERATED ALWAYS AS (CASE reference_type
        WHEN 'CVE' THEN 'CVE Program'
        WHEN 'CWE' THEN 'MITRE CWE'
        ELSE 'OWASP Top 10'
    END) STORED,
    link VARCHAR(128) NOT NULL CHECK (link LIKE 'https://%'),
    verified_on DATE NOT NULL,
    recorded_by UUID NOT NULL,
    PRIMARY KEY (organization_id, client_id, finding_id, reference_type, identifier),
    FOREIGN KEY (organization_id, client_id, finding_id, engagement_id, issuer_namespace)
        REFERENCES findings (organization_id, client_id, finding_id, engagement_id, issuer_namespace)
        ON DELETE RESTRICT
);

CREATE TABLE finding_priority_audit (
    organization_id UUID NOT NULL,
    client_id UUID NOT NULL,
    finding_id UUID NOT NULL,
    engagement_id UUID NOT NULL,
    issuer_namespace VARCHAR(80) NOT NULL,
    finding_revision BIGINT NOT NULL CHECK (finding_revision >= 1),
    prior_priority VARCHAR(8) CHECK (prior_priority IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),
    priority VARCHAR(8) NOT NULL CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),
    rationale VARCHAR(1000) NOT NULL CHECK (length(trim(rationale)) > 0),
    recorded_by UUID NOT NULL,
    recorded_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (organization_id, client_id, finding_id, finding_revision),
    FOREIGN KEY (organization_id, client_id, finding_id, engagement_id, issuer_namespace)
        REFERENCES findings (organization_id, client_id, finding_id, engagement_id, issuer_namespace)
        ON DELETE RESTRICT,
    CHECK (prior_priority IS DISTINCT FROM priority)
);

CREATE TABLE sla_policy_versions (
    organization_id UUID NOT NULL,
    client_id UUID NOT NULL,
    version INTEGER NOT NULL CHECK (version > 0),
    effective_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    start_event VARCHAR(16) NOT NULL CHECK (start_event IN ('FINALIZED')),
    priority VARCHAR(8) NOT NULL CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),
    time_basis VARCHAR(16) NOT NULL CHECK (time_basis IN ('ELAPSED', 'BUSINESS_DAYS')),
    timezone VARCHAR(80) NOT NULL CHECK (length(timezone) > 0),
    days INTEGER NOT NULL CHECK (days BETWEEN 1 AND 366),
    holidays DATE[] NOT NULL DEFAULT '{}'
        CHECK (cardinality(holidays) <= 366 AND array_position(holidays, NULL::date) IS NULL),
    PRIMARY KEY (organization_id, client_id, version, priority),
    FOREIGN KEY (organization_id, client_id)
        REFERENCES clients (organization_id, client_id) ON DELETE RESTRICT,
    CHECK (time_basis <> 'ELAPSED' OR cardinality(holidays) = 0)
);

CREATE TABLE sla_assignments (
    organization_id UUID NOT NULL,
    client_id UUID NOT NULL,
    finding_id UUID NOT NULL,
    engagement_id UUID NOT NULL,
    issuer_namespace VARCHAR(80) NOT NULL,
    policy_version INTEGER NOT NULL,
    priority VARCHAR(8) NOT NULL,
    timezone VARCHAR(80) NOT NULL,
    started_at TIMESTAMPTZ NOT NULL,
    original_due_at TIMESTAMPTZ NOT NULL CHECK (original_due_at > started_at),
    PRIMARY KEY (organization_id, client_id, finding_id),
    FOREIGN KEY (organization_id, client_id, finding_id, engagement_id, issuer_namespace)
        REFERENCES findings (organization_id, client_id, finding_id, engagement_id, issuer_namespace)
        ON DELETE RESTRICT,
    FOREIGN KEY (organization_id, client_id, policy_version, priority)
        REFERENCES sla_policy_versions (organization_id, client_id, version, priority)
        ON DELETE RESTRICT
);

CREATE TABLE sla_extensions (
    organization_id UUID NOT NULL,
    client_id UUID NOT NULL,
    finding_id UUID NOT NULL,
    revision BIGINT NOT NULL CHECK (revision > 0),
    prior_due_at TIMESTAMPTZ NOT NULL,
    due_at TIMESTAMPTZ NOT NULL CHECK (due_at > prior_due_at),
    actor_id UUID NOT NULL,
    rationale VARCHAR(1000) NOT NULL CHECK (length(trim(rationale)) > 0),
    recorded_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (organization_id, client_id, finding_id, revision),
    FOREIGN KEY (organization_id, client_id, finding_id)
        REFERENCES sla_assignments (organization_id, client_id, finding_id) ON DELETE RESTRICT
);

CREATE FUNCTION judgeit_reject_sla_mutation() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    RAISE EXCEPTION 'IMMUTABLE_SLA_HISTORY' USING ERRCODE = 'check_violation';
END;
$$;

CREATE TRIGGER sla_assignments_no_update_delete BEFORE UPDATE OR DELETE ON sla_assignments
    FOR EACH ROW EXECUTE FUNCTION judgeit_reject_sla_mutation();
CREATE TRIGGER sla_assignments_no_truncate BEFORE TRUNCATE ON sla_assignments
    FOR EACH STATEMENT EXECUTE FUNCTION judgeit_reject_sla_mutation();

CREATE TRIGGER sla_extensions_no_update_delete BEFORE UPDATE OR DELETE ON sla_extensions
    FOR EACH ROW EXECUTE FUNCTION judgeit_reject_sla_mutation();
CREATE TRIGGER sla_extensions_no_truncate BEFORE TRUNCATE ON sla_extensions
    FOR EACH STATEMENT EXECUTE FUNCTION judgeit_reject_sla_mutation();
