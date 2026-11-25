CREATE TABLE ci_sla_policy_versions (
    organization_id UUID NOT NULL,
    client_id UUID NOT NULL,
    version INTEGER NOT NULL CHECK (version > 0),
    effective_at TIMESTAMPTZ NOT NULL,
    start_event VARCHAR(16) NOT NULL CHECK (start_event IN ('FINALIZED')),
    priority VARCHAR(8) NOT NULL CHECK (priority IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),
    time_basis VARCHAR(16) NOT NULL CHECK (time_basis IN ('ELAPSED', 'BUSINESS_DAYS')),
    timezone VARCHAR(80) NOT NULL CHECK (length(timezone) > 0),
    days INTEGER NOT NULL CHECK (days BETWEEN 1 AND 366),
    holidays DATE[] NOT NULL CHECK (cardinality(holidays) <= 366 AND array_position(holidays, NULL::date) IS NULL),
    PRIMARY KEY (organization_id, client_id, version),
    FOREIGN KEY (organization_id, client_id)
        REFERENCES ci_clients (organization_id, client_id) ON DELETE RESTRICT,
    CHECK (time_basis <> 'ELAPSED' OR cardinality(holidays) = 0)
);
