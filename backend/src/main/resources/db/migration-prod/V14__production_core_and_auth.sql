CREATE TABLE organizations (
    organization_id UUID PRIMARY KEY,
    name VARCHAR(160) NOT NULL CHECK (length(trim(name)) > 0),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE clients (
    organization_id UUID NOT NULL,
    client_id UUID NOT NULL,
    name VARCHAR(160) NOT NULL CHECK (length(trim(name)) > 0),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (organization_id, client_id),
    FOREIGN KEY (organization_id)
        REFERENCES organizations (organization_id) ON DELETE RESTRICT
);

CREATE TABLE engagements (
    organization_id UUID NOT NULL,
    client_id UUID NOT NULL,
    engagement_id UUID NOT NULL,
    name VARCHAR(200) NOT NULL CHECK (length(trim(name)) > 0),
    source_engagement_id BIGINT CHECK (source_engagement_id IS NULL OR source_engagement_id > 0),
    issuer_namespace VARCHAR(80) NOT NULL DEFAULT 'research'
        CHECK (issuer_namespace ~ '^[A-Za-z0-9][A-Za-z0-9._:-]{0,79}$'),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (organization_id, client_id, engagement_id),
    FOREIGN KEY (organization_id, client_id)
        REFERENCES clients (organization_id, client_id) ON DELETE RESTRICT
);

CREATE TABLE users (
    user_id UUID PRIMARY KEY,
    email VARCHAR(254) NOT NULL CHECK (length(trim(email)) > 0),
    display_name VARCHAR(120) NOT NULL CHECK (length(trim(display_name)) > 0),
    password_hash VARCHAR(100) NOT NULL CHECK (length(password_hash) >= 60),
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE UNIQUE INDEX users_lower_email_uidx ON users (lower(email));

CREATE TABLE user_memberships (
    user_id UUID NOT NULL,
    organization_id UUID NOT NULL,
    role VARCHAR(24) NOT NULL CHECK (role IN ('AUDITOR', 'SENIOR_AUDITOR', 'ADMIN')),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, organization_id),
    FOREIGN KEY (user_id)
        REFERENCES users (user_id) ON DELETE RESTRICT,
    FOREIGN KEY (organization_id)
        REFERENCES organizations (organization_id) ON DELETE RESTRICT
);
