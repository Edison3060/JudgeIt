CREATE TABLE ci_sla_assignments (
    organization_id UUID NOT NULL,
    client_id UUID NOT NULL,
    finding_id UUID NOT NULL,
    engagement_id UUID NOT NULL,
    issuer_namespace VARCHAR(80) NOT NULL,
    policy_version INTEGER NOT NULL,
    timezone VARCHAR(80) NOT NULL,
    started_at TIMESTAMPTZ NOT NULL,
    original_due_at TIMESTAMPTZ NOT NULL CHECK (original_due_at > started_at),
    PRIMARY KEY (organization_id, client_id, finding_id),
    FOREIGN KEY (organization_id, client_id, finding_id, engagement_id, issuer_namespace)
        REFERENCES ci_findings (organization_id, client_id, finding_id, authoring_engagement_id, authoring_issuer)
        ON DELETE RESTRICT,
    FOREIGN KEY (organization_id, client_id, policy_version)
        REFERENCES ci_sla_policy_versions (organization_id, client_id, version) ON DELETE RESTRICT
);

CREATE TABLE ci_sla_extensions (
    organization_id UUID NOT NULL,
    client_id UUID NOT NULL,
    finding_id UUID NOT NULL,
    revision BIGINT NOT NULL CHECK (revision > 0),
    prior_due_at TIMESTAMPTZ NOT NULL,
    due_at TIMESTAMPTZ NOT NULL CHECK (due_at > prior_due_at),
    actor_id UUID NOT NULL,
    rationale VARCHAR(1000) NOT NULL CHECK (length(trim(rationale)) > 0),
    recorded_at TIMESTAMPTZ NOT NULL,
    PRIMARY KEY (organization_id, client_id, finding_id, revision),
    FOREIGN KEY (organization_id, client_id, finding_id)
        REFERENCES ci_sla_assignments (organization_id, client_id, finding_id) ON DELETE RESTRICT
);

CREATE FUNCTION ci_reject_sla_mutation() RETURNS trigger LANGUAGE plpgsql AS $$
BEGIN
    RAISE EXCEPTION 'IMMUTABLE_SLA_HISTORY' USING ERRCODE = 'check_violation';
END;
$$;

CREATE TRIGGER ci_sla_assignment_no_update_delete BEFORE UPDATE OR DELETE ON ci_sla_assignments
    FOR EACH ROW EXECUTE FUNCTION ci_reject_sla_mutation();
CREATE TRIGGER ci_sla_assignment_no_truncate BEFORE TRUNCATE ON ci_sla_assignments
    FOR EACH STATEMENT EXECUTE FUNCTION ci_reject_sla_mutation();
CREATE TRIGGER ci_sla_extension_no_update_delete BEFORE UPDATE OR DELETE ON ci_sla_extensions
    FOR EACH ROW EXECUTE FUNCTION ci_reject_sla_mutation();
CREATE TRIGGER ci_sla_extension_no_truncate BEFORE TRUNCATE ON ci_sla_extensions
    FOR EACH STATEMENT EXECUTE FUNCTION ci_reject_sla_mutation();
