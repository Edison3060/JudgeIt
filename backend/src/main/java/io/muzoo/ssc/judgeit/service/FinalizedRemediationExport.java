package io.muzoo.ssc.judgeit.service;

import io.muzoo.ssc.judgeit.domain.Finding;
import io.muzoo.ssc.judgeit.domain.FindingSourceLink;
import io.muzoo.ssc.judgeit.policy.AccessPolicy.Action;
import io.muzoo.ssc.judgeit.policy.AccessPolicy.Resource;
import io.muzoo.ssc.judgeit.repository.ImportRepository.TrustedScope;
import io.muzoo.ssc.judgeit.security.SessionRegistry.Identity;
import io.muzoo.ssc.judgeit.security.TenantGuard;
import io.muzoo.ssc.judgeit.service.RemediationExportService.AssetBinding;
import io.muzoo.ssc.judgeit.service.RemediationExportService.FindingSelection;
import io.muzoo.ssc.judgeit.service.RemediationExportService.Scope;
import io.muzoo.ssc.judgeit.web.dto.RemediationTaskExport;
import io.muzoo.ssc.judgeit.web.dto.RemediationTaskExport.Metadata;
import tools.jackson.databind.json.JsonMapper;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.time.Instant;
import java.util.HashMap;
import java.util.HashSet;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.regex.Pattern;

public final class FinalizedRemediationExport {
    private static final int MAX_FINDINGS = 1_000;
    private static final int MAX_BYTES = 1_000_000;
    private static final int MAX_EXPORTS = 32;
    private static final Pattern NAMESPACE = Pattern.compile("[A-Za-z0-9._-]{1,120}");
    private static final JsonMapper JSON = JsonMapper.builder().build();

    public record FindingRevision(UUID findingId, long revision) {
        public FindingRevision {
            if (findingId == null || revision < 1) throw new IllegalArgumentException("INVALID_FINDING_REVISION");
        }
    }

    public record SnapshotFinding(Finding finding, FindingSelection selection,
                                  FindingRevision approvedMetadataRevision, Metadata metadata) {
        public SnapshotFinding {
            Objects.requireNonNull(finding);
            Objects.requireNonNull(selection);
            Objects.requireNonNull(approvedMetadataRevision);
            Objects.requireNonNull(metadata);
        }
    }

    public record Snapshot(TrustedScope scope, String producerNamespace, UUID recipientTenantId,
                           List<SnapshotFinding> findings, List<AssetBinding> assets) {
        public Snapshot {
            Objects.requireNonNull(scope);
            Objects.requireNonNull(recipientTenantId);
            if (producerNamespace == null || !NAMESPACE.matcher(producerNamespace).matches()) {
                throw new IllegalArgumentException("INVALID_PRODUCER_NAMESPACE");
            }
            findings = List.copyOf(findings);
            assets = List.copyOf(assets);
        }
    }

    @FunctionalInterface
    public interface SnapshotReader {
        Snapshot read(TrustedScope scope, List<FindingRevision> requested);
    }

    public record AuditReceipt(UUID exportId, UUID actorId, TrustedScope scope, Instant generatedAt,
                               List<FindingRevision> findings, int taskCount, String sha256) {
        public AuditReceipt {
            findings = List.copyOf(findings);
        }
    }

    public static final class Artifact {
        private final AuditReceipt receipt;
        private final byte[] bytes;

        private Artifact(AuditReceipt receipt, byte[] bytes) {
            this.receipt = receipt;
            this.bytes = bytes;
        }

        public AuditReceipt receipt() {
            return receipt;
        }

        public byte[] bytes() {
            return bytes.clone();
        }
    }

    private record Batch(String schemaVersion, String sourceApp, String producerNamespace, UUID tenantId,
                         UUID exportId, String generatedAt, List<RemediationTaskExport> tasks) {}

    private final TenantGuard tenants;
    private final SnapshotReader snapshots;
    private final Clock clock;
    private final RemediationExportService identities = new RemediationExportService();
    private final Map<UUID, Artifact> exports = new HashMap<>();

    public FinalizedRemediationExport(TenantGuard tenants, SnapshotReader snapshots, Clock clock) {
        this.tenants = Objects.requireNonNull(tenants);
        this.snapshots = Objects.requireNonNull(snapshots);
        this.clock = Objects.requireNonNull(clock);
    }

    public synchronized AuditReceipt create(TrustedScope scope, String token, List<FindingRevision> requests) {
        var actor = authorize(scope, token);
        if (requests == null || requests.isEmpty() || requests.size() > MAX_FINDINGS) {
            throw new IllegalArgumentException("INVALID_FINDING_COUNT");
        }
        var requested = List.copyOf(requests);
        if (requested.stream().map(FindingRevision::findingId).distinct().count() != requested.size()) {
            throw new IllegalArgumentException("DUPLICATE_FINDING_ID");
        }
        if (exports.size() >= MAX_EXPORTS) throw new IllegalStateException("EXPORT_CAPACITY");

        var snapshot = snapshots.read(scope, requested);
        if (snapshot == null) throw new IllegalArgumentException("INCOMPLETE_EXPORT_SELECTION");
        if (!scope.equals(snapshot.scope())) throw new SecurityException("ACCESS_DENIED");
        var findings = select(scope, requested, snapshot.findings());
        var outboundScope = new Scope(scope.organizationId(), scope.clientId());
        var selectedAssets = identities.projectIdentities(outboundScope,
                requested.stream().map(revision -> findings.get(revision.findingId()).selection()).toList(),
                snapshot.assets());
        var tasks = selectedAssets.stream().map(task -> RemediationTaskExport.project(task.sourceFindingId(),
                task.sourceLogIds(), task.assetRef(), findings.get(task.sourceFindingId()).metadata())).toList();

        var now = clock.instant();
        if (findings.values().stream().anyMatch(finding -> finding.metadata().deadline().sourceEventAt().isAfter(now))) {
            throw new IllegalArgumentException("FUTURE_SLA_EVENT");
        }
        var exportId = UUID.randomUUID();
        var bytes = JSON.writeValueAsBytes(new Batch("judgeit-remediation/1", "JudgeIt", snapshot.producerNamespace(),
                snapshot.recipientTenantId(), exportId, RemediationTaskExport.utc(now), tasks));
        if (bytes.length > MAX_BYTES) throw new IllegalArgumentException("EXPORT_TOO_LARGE");

        var receipt = new AuditReceipt(exportId, actor.userId(), scope, now, requested, tasks.size(), sha256(bytes));
        if (exports.putIfAbsent(exportId, new Artifact(receipt, bytes)) != null) {
            throw new IllegalStateException("EXPORT_ID_COLLISION");
        }
        return receipt;
    }

    public synchronized Artifact download(TrustedScope scope, String token, UUID exportId) {
        authorize(scope, token);
        var saved = exports.get(exportId);
        if (saved == null || !scope.equals(saved.receipt().scope())) {
            throw new IllegalArgumentException("EXPORT_NOT_FOUND");
        }
        return saved;
    }

    private Identity authorize(TrustedScope scope, String token) {
        return tenants.requireIdentity(token, Action.EXPORT_REMEDIATION,
                new Resource(scope.organizationId(), scope.clientId(), scope.engagementId(), false));
    }

    private static Map<UUID, SnapshotFinding> select(TrustedScope scope, List<FindingRevision> requested,
                                                    List<SnapshotFinding> rows) {
        if (rows.size() != requested.size()) throw new IllegalArgumentException("INCOMPLETE_EXPORT_SELECTION");
        var revisions = new HashMap<UUID, Long>();
        for (var revision : requested) revisions.put(revision.findingId(), revision.revision());

        var selected = new HashMap<UUID, SnapshotFinding>();
        for (var row : rows) {
            var finding = row.finding();
            var identity = finding.identity();
            if (!scope.organizationId().equals(identity.organizationId()) || !scope.clientId().equals(identity.clientId())) {
                throw new SecurityException("ACCESS_DENIED");
            }
            if (!revisions.containsKey(identity.findingId()) || selected.putIfAbsent(identity.findingId(), row) != null) {
                throw new IllegalArgumentException("INCOMPLETE_EXPORT_SELECTION");
            }
            if (revisions.get(identity.findingId()) != finding.revision()) {
                throw new IllegalArgumentException("STALE_FINDING_REVISION");
            }
            if (finding.status() != Finding.Status.FINALIZED) {
                throw new IllegalArgumentException("FINDING_NOT_FINALIZED");
            }
            if (!new FindingRevision(identity.findingId(), finding.revision()).equals(row.approvedMetadataRevision())) {
                throw new IllegalArgumentException("STALE_EXPORT_METADATA");
            }
            verifySourceLinks(scope, finding, row.selection());
        }
        return selected;
    }

    private static void verifySourceLinks(TrustedScope scope, Finding finding, FindingSelection selection) {
        if (!finding.identity().equals(selection.finding())) throw new SecurityException("ACCESS_DENIED");
        var expected = new HashSet<>(finding.sourceLogIds());
        if (expected.size() != finding.sourceLogIds().size() || expected.size() != selection.sourceLinks().size()) {
            throw new IllegalArgumentException("INCONSISTENT_FINDING_PROVENANCE");
        }
        for (FindingSourceLink link : selection.sourceLinks()) {
            var source = link.source();
            if (!scope.engagementId().equals(source.engagementId()) || !scope.issuerNamespace().equals(source.issuerNamespace())) {
                throw new SecurityException("ACCESS_DENIED");
            }
            if (!expected.remove(source.sourceLogId())) {
                throw new IllegalArgumentException("INCONSISTENT_FINDING_PROVENANCE");
            }
        }
    }

    private static String sha256(byte[] bytes) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException unavailable) {
            throw new IllegalStateException("SHA256_UNAVAILABLE", unavailable);
        }
    }
}
