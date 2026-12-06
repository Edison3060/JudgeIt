BEGIN;
INSERT INTO ci_organizations VALUES ('00000000-0000-0000-0000-000000000001');
INSERT INTO ci_clients VALUES ('00000000-0000-0000-0000-000000000001', '00000000-0000-0000-0000-000000000002');
INSERT INTO ci_engagements VALUES (
    '00000000-0000-0000-0000-000000000001', '00000000-0000-0000-0000-000000000002',
    '00000000-0000-0000-0000-000000000003'
);
INSERT INTO ci_source_logs (
    organization_id, client_id, engagement_id, issuer_namespace, source_log_id, raw_log, file_sha256
)
SELECT organization_id, client_id, engagement_id, 'synthetic.research',
    '53f2d3a5-2a98-45ca-9ce5-8c78b9b21100', '{"title":"Synthetic recovery evidence"}',
    encode(sha256(convert_to('synthetic recovery file', 'UTF8')), 'hex')
FROM ci_engagements;
INSERT INTO ci_import_batches (
    batch_id, organization_id, client_id, engagement_id, issuer_namespace,
    source_app, source_engagement_id, file_sha256, selected_count, omitted_count
)
SELECT '00000000-0000-0000-0000-000000000004', organization_id, client_id, engagement_id,
    issuer_namespace, 'RESEARCH', 1, file_sha256, 1, 0
FROM ci_source_logs;
INSERT INTO ci_import_source_digests
SELECT organization_id, client_id, engagement_id, issuer_namespace, source_log_id,
    encode(sha256(convert_to(raw_log::text, 'UTF8')), 'hex')
FROM ci_source_logs;
INSERT INTO ci_import_batch_sources
SELECT batch_id, b.organization_id, b.client_id, b.engagement_id, b.issuer_namespace, d.source_log_id
FROM ci_import_batches b
JOIN ci_import_source_digests d USING (organization_id, client_id, engagement_id, issuer_namespace);
INSERT INTO ci_findings
SELECT organization_id, client_id, '00000000-0000-0000-0000-000000000005', 'Synthetic finding'
FROM ci_clients;
INSERT INTO ci_finding_source_links
SELECT s.organization_id, s.client_id, f.finding_id, s.engagement_id, s.issuer_namespace, s.source_log_id
FROM ci_source_logs s JOIN ci_findings f USING (organization_id, client_id);
CREATE TABLE z_drill_report_snapshots (
    organization_id UUID NOT NULL,
    client_id UUID NOT NULL,
    finding_id UUID NOT NULL,
    report_id UUID PRIMARY KEY,
    revision INTEGER NOT NULL CHECK (revision > 0),
    snapshot JSONB NOT NULL,
    snapshot_sha256 CHAR(64) NOT NULL,
    FOREIGN KEY (organization_id, client_id, finding_id)
        REFERENCES ci_findings (organization_id, client_id, finding_id)
);
INSERT INTO z_drill_report_snapshots
SELECT organization_id, client_id, finding_id, '00000000-0000-0000-0000-000000000006',
    2, payload, encode(sha256(convert_to(payload::text, 'UTF8')), 'hex')
FROM ci_findings CROSS JOIN (VALUES ('{"summary":"Synthetic report revision"}'::jsonb)) AS seed(payload);
COMMIT;
