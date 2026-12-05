ALTER TABLE ci_findings
    ADD COLUMN grouping_vulnerability_id UUID,
    ADD COLUMN grouping_asset_id UUID,
    ADD CONSTRAINT ci_grouping_fields CHECK (
        (grouping_vulnerability_id IS NULL AND grouping_asset_id IS NULL)
        OR (grouping_vulnerability_id IS NOT NULL AND grouping_asset_id IS NOT NULL
            AND authoring_engagement_id IS NOT NULL AND authoring_issuer IS NOT NULL)
    ),
    ADD CONSTRAINT ci_grouping_identity UNIQUE
        (organization_id, client_id, authoring_engagement_id, authoring_issuer,
         grouping_vulnerability_id, grouping_asset_id);
