package io.muzoo.ssc.judgeit.service;

import io.muzoo.ssc.judgeit.domain.FindingIdentity;
import io.muzoo.ssc.judgeit.domain.FindingSourceLink;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;

public final class RemediationExportService {
    private static final int MAX_TASKS = 1000;
    private static final int MAX_SOURCE_LOGS = 100;
    private static final Pattern ASSET_REFERENCE = Pattern.compile("[A-Za-z0-9._:-]{1,120}");

    public record Scope(UUID organizationId, UUID clientId) {
        public Scope {
            Objects.requireNonNull(organizationId);
            Objects.requireNonNull(clientId);
        }

        private boolean contains(FindingIdentity finding) {
            return organizationId.equals(finding.organizationId()) && clientId.equals(finding.clientId());
        }
    }

    public record AssetBinding(Scope scope, UUID localAssetId, String assetRef) {
        public AssetBinding {
            Objects.requireNonNull(scope);
            Objects.requireNonNull(localAssetId);
            if (assetRef == null || !ASSET_REFERENCE.matcher(assetRef).matches()) {
                throw new IllegalArgumentException("INVALID_ASSET_REFERENCE");
            }
        }
    }

    public record FindingSelection(FindingIdentity finding, List<FindingSourceLink> sourceLinks, List<UUID> localAssetIds) {
        public FindingSelection {
            Objects.requireNonNull(finding);
            if (sourceLinks.isEmpty() || sourceLinks.size() > MAX_SOURCE_LOGS) {
                throw new IllegalArgumentException("INVALID_SOURCE_LOG_COUNT");
            }
            if (localAssetIds.isEmpty() || localAssetIds.size() > MAX_TASKS) {
                throw new IllegalArgumentException("INVALID_ASSET_COUNT");
            }
            sourceLinks = List.copyOf(sourceLinks);
            localAssetIds = List.copyOf(localAssetIds);
        }
    }

    public record TaskIdentity(UUID sourceFindingId, List<UUID> sourceLogIds, String assetRef) {
        public TaskIdentity {
            sourceLogIds = List.copyOf(sourceLogIds);
        }
    }

    public List<TaskIdentity> projectIdentities(Scope scope, List<FindingSelection> selections, List<AssetBinding> bindings) {
        Objects.requireNonNull(scope);
        if (selections.isEmpty() || selections.size() > MAX_TASKS) {
            throw new IllegalArgumentException("INVALID_FINDING_COUNT");
        }

        Map<UUID, String> references = scopedReferences(scope, bindings);
        Set<UUID> findings = new HashSet<>();
        List<TaskIdentity> tasks = new ArrayList<>();
        for (FindingSelection selection : selections) {
            FindingIdentity finding = selection.finding();
            if (!scope.contains(finding)) {
                throw new IllegalArgumentException("INVALID_FINDING_SCOPE");
            }
            if (!findings.add(finding.findingId())) {
                throw new IllegalArgumentException("DUPLICATE_FINDING_ID");
            }
            List<UUID> sourceLogIds = sourceIds(selection);
            if (tasks.size() + selection.localAssetIds().size() > MAX_TASKS) {
                throw new IllegalArgumentException("INVALID_TASK_COUNT");
            }
            Set<UUID> assets = new HashSet<>();
            for (UUID localAssetId : selection.localAssetIds()) {
                if (!assets.add(localAssetId)) {
                    throw new IllegalArgumentException("DUPLICATE_FINDING_ASSET");
                }
                String assetRef = references.get(localAssetId);
                if (assetRef == null) {
                    throw new IllegalArgumentException("UNRESOLVED_ASSET_BINDING");
                }
                tasks.add(new TaskIdentity(finding.findingId(), sourceLogIds, assetRef));
            }
        }
        return List.copyOf(tasks);
    }

    private static Map<UUID, String> scopedReferences(Scope scope, List<AssetBinding> bindings) {
        Map<UUID, String> references = new HashMap<>();
        Set<String> seenReferences = new HashSet<>();
        for (AssetBinding binding : bindings) {
            if (!scope.equals(binding.scope())) {
                continue;
            }
            String previous = references.putIfAbsent(binding.localAssetId(), binding.assetRef());
            if (binding.assetRef().equals(previous)) {
                throw new IllegalArgumentException("DUPLICATE_ASSET_BINDING");
            }
            if (previous != null || !seenReferences.add(binding.assetRef())) {
                throw new IllegalArgumentException("AMBIGUOUS_ASSET_BINDING");
            }
        }
        return references;
    }

    private static List<UUID> sourceIds(FindingSelection selection) {
        Set<UUID> seen = new HashSet<>();
        List<UUID> ids = new ArrayList<>();
        for (FindingSourceLink link : selection.sourceLinks()) {
            if (!selection.finding().equals(link.finding())) {
                throw new IllegalArgumentException("INVALID_FINDING_SOURCE_LINK");
            }
            UUID id = link.source().sourceLogId();
            if (!seen.add(id)) {
                throw new IllegalArgumentException("DUPLICATE_SOURCE_LOG_ID");
            }
            ids.add(id);
        }
        return ids;
    }
}
