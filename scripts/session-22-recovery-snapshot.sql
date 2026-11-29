SELECT jsonb_build_object(
    'organization', to_jsonb(o),
    'client', to_jsonb(c),
    'engagement', to_jsonb(e),
    'source', to_jsonb(s),
    'batch', to_jsonb(b),
    'digest', to_jsonb(d),
    'batchSource', to_jsonb(bs),
    'finding', to_jsonb(f),
    'findingSource', to_jsonb(fs),
    'reportFixture', to_jsonb(r)
)
FROM ci_source_logs s
JOIN ci_organizations o USING (organization_id)
JOIN ci_clients c USING (organization_id, client_id)
JOIN ci_engagements e USING (organization_id, client_id, engagement_id)
JOIN ci_import_source_digests d USING (organization_id, client_id, engagement_id, issuer_namespace, source_log_id)
JOIN ci_import_batch_sources bs USING (organization_id, client_id, engagement_id, issuer_namespace, source_log_id)
JOIN ci_import_batches b USING (batch_id, organization_id, client_id, engagement_id, issuer_namespace)
JOIN ci_finding_source_links fs USING (organization_id, client_id, engagement_id, issuer_namespace, source_log_id)
JOIN ci_findings f USING (organization_id, client_id, finding_id)
JOIN z_drill_report_snapshots r USING (organization_id, client_id, finding_id)
WHERE b.file_sha256 = s.file_sha256
  AND d.log_sha256 = encode(sha256(convert_to(s.raw_log::text, 'UTF8')), 'hex')
  AND r.snapshot_sha256 = encode(sha256(convert_to(r.snapshot::text, 'UTF8')), 'hex')
  AND b.selected_count = (SELECT count(*) FROM ci_import_batch_sources x WHERE x.batch_id = b.batch_id)
ORDER BY s.source_log_id, f.finding_id, r.report_id;
