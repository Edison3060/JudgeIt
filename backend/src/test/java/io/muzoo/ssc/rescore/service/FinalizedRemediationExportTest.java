package io.muzoo.ssc.rescore.service;

import io.muzoo.ssc.rescore.domain.CvssAssessment;
import io.muzoo.ssc.rescore.domain.Finding;
import io.muzoo.ssc.rescore.domain.FindingIdentity;
import io.muzoo.ssc.rescore.domain.FindingPriority.Level;
import io.muzoo.ssc.rescore.domain.FindingSourceLink;
import io.muzoo.ssc.rescore.domain.SourceLogIdentity;
import io.muzoo.ssc.rescore.policy.AccessPolicy.Principal;
import io.muzoo.ssc.rescore.policy.AccessPolicy.Role;
import io.muzoo.ssc.rescore.repository.ImportRepository.TrustedScope;
import io.muzoo.ssc.rescore.security.SessionRegistry;
import io.muzoo.ssc.rescore.security.SessionRegistry.Identity;
import io.muzoo.ssc.rescore.security.TenantGuard;
import io.muzoo.ssc.rescore.service.FinalizedRemediationExport.FindingRevision;
import io.muzoo.ssc.rescore.service.FinalizedRemediationExport.Snapshot;
import io.muzoo.ssc.rescore.service.FinalizedRemediationExport.SnapshotFinding;
import io.muzoo.ssc.rescore.service.RemediationExportService.AssetBinding;
import io.muzoo.ssc.rescore.service.RemediationExportService.FindingSelection;
import io.muzoo.ssc.rescore.service.RemediationExportService.Scope;
import io.muzoo.ssc.rescore.web.dto.RemediationTaskExport.Deadline;
import io.muzoo.ssc.rescore.web.dto.RemediationTaskExport.Metadata;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.ObjectNode;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class FinalizedRemediationExportTest {
    private static final UUID ORG = UUID.randomUUID();
    private static final UUID CLIENT = UUID.randomUUID();
    private static final UUID ENGAGEMENT = UUID.randomUUID();
    private static final UUID ASSET = UUID.randomUUID();
    private static final UUID LEAD = UUID.randomUUID();
    private static final UUID TENANT = UUID.fromString("11111111-1111-4111-8111-111111111111");
    private static final UUID FINDING_ID = UUID.fromString("33333333-3333-4333-8333-333333333333");
    private static final UUID LOG_ID = UUID.fromString("44444444-4444-4444-8444-444444444444");
    private static final TrustedScope SCOPE = new TrustedScope(ORG, CLIENT, ENGAGEMENT, "research-synthetic");
    private static final Scope ASSET_SCOPE = new Scope(ORG, CLIENT);
    private static final Instant NOW = Instant.parse("2026-11-28T02:10:00Z");
    private static final Clock CLOCK = Clock.fixed(NOW, ZoneOffset.UTC);
    private static final FindingRevision REVISION = new FindingRevision(FINDING_ID, 7);
    private static final Finding.DraftText PRIVATE_COPY =
            new Finding.DraftText("Private title", "Private description", "Private impact", "Private remediation");
    private static final List<AssetBinding> ASSETS = List.of(new AssetBinding(ASSET_SCOPE, ASSET, "synthetic:server-a"));
    private static final Metadata METADATA = new Metadata(new CvssAssessment(
            "CVSS:4.0/AV:N/AC:L/AT:N/PR:N/UI:N/VC:H/VI:H/VA:H/SC:N/SI:N/SA:N",
            CvssAssessment.Nomenclature.B, new BigDecimal("9.3"), new BigDecimal("9.3"), "synthetic"),
            Level.HIGH, "Isolated synthetic asset", "Apply the approved configuration baseline",
            new Deadline(Instant.parse("2026-11-28T02:00:00Z"), Instant.parse("2026-12-01T12:00:00.123456789Z"),
                    "sla/7", "Asia/Bangkok"));

    private final SessionRegistry sessions = new SessionRegistry(CLOCK, Duration.ofMinutes(30));
    private final TenantGuard tenants = new TenantGuard(sessions, Map.of(
            LEAD, new Principal(ORG, Role.LEAD_AUDITOR, Set.of(CLIENT), Set.of(ENGAGEMENT)))::get);
    private final String leadToken = sessions.issue(new Identity(LEAD, ORG)).token();

    @Test
    void finalizedSnapshotMatchesGoldenWireAndRecordsExactAudit() throws Exception {
        var row = row(Finding.Status.FINALIZED, SCOPE, FINDING_ID, REVISION.revision());
        var exporter = new FinalizedRemediationExport(tenants, (scope, requested) -> {
            assertEquals(SCOPE, scope);
            assertEquals(List.of(REVISION), requested);
            return snapshot(List.of(row));
        }, CLOCK);

        var receipt = exporter.create(SCOPE, leadToken, List.of(REVISION));
        var artifact = exporter.download(SCOPE, leadToken, receipt.exportId());
        assertEquals(receipt, artifact.receipt());
        assertEquals(LEAD, receipt.actorId());
        assertEquals(SCOPE, receipt.scope());
        assertEquals(NOW, receipt.generatedAt());
        assertEquals(List.of(REVISION), receipt.findings());
        assertEquals(1, receipt.taskCount());
        assertEquals(HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(artifact.bytes())),
                receipt.sha256());

        var mapper = JsonMapper.builder().build();
        var fixture = Path.of("contracts/fixtures/session-20/valid-finalized.json");
        if (!Files.isRegularFile(fixture)) fixture = Path.of("..").resolve(fixture);
        var expected = (ObjectNode) mapper.readTree(Files.readAllBytes(fixture));
        expected.put("exportId", receipt.exportId().toString());
        assertEquals(expected, mapper.readTree(artifact.bytes()));
        assertEquals(Finding.Status.FINALIZED, row.finding().status());
        assertEquals(REVISION.revision(), row.finding().revision());
        assertEquals(List.of(LOG_ID), row.finding().sourceLogIds());
    }

    @Test
    void separateCreatesAreIdentifiableAndDownloadsUseTheSavedBytes() {
        var exporter = new FinalizedRemediationExport(tenants,
                (scope, requested) -> snapshot(List.of(row(Finding.Status.FINALIZED, SCOPE, FINDING_ID, 7))), CLOCK);
        var first = exporter.create(SCOPE, leadToken, List.of(REVISION));
        var second = exporter.create(SCOPE, leadToken, List.of(REVISION));
        assertNotEquals(first.exportId(), second.exportId());
        assertNotEquals(first.sha256(), second.sha256());

        var before = exporter.download(SCOPE, leadToken, first.exportId()).bytes();
        var mutation = exporter.download(SCOPE, leadToken, first.exportId()).bytes();
        mutation[0] = 0;
        var after = exporter.download(SCOPE, leadToken, first.exportId());
        assertArrayEquals(before, after.bytes());
        assertEquals(first, after.receipt());
    }

    @Test
    void deniedActorsCannotReadSnapshotsOrDownloadArtifacts() {
        var auditor = UUID.randomUUID();
        var memberships = Map.of(
                LEAD, new Principal(ORG, Role.LEAD_AUDITOR, Set.of(CLIENT), Set.of(ENGAGEMENT)),
                auditor, new Principal(ORG, Role.AUDITOR, Set.of(CLIENT), Set.of(ENGAGEMENT)));
        var auditorToken = sessions.issue(new Identity(auditor, ORG)).token();
        var reads = new AtomicInteger();
        var exporter = new FinalizedRemediationExport(new TenantGuard(sessions, memberships::get),
                (scope, requested) -> {
                    reads.incrementAndGet();
                    return snapshot(List.of(row(Finding.Status.FINALIZED, SCOPE, FINDING_ID, 7)));
                }, CLOCK);

        assertEquals("ACCESS_DENIED", assertThrows(SecurityException.class,
                () -> exporter.create(SCOPE, auditorToken, List.of(REVISION))).getMessage());
        assertEquals(0, reads.get());
        var approved = exporter.create(SCOPE, leadToken, List.of(REVISION));
        assertEquals("ACCESS_DENIED", assertThrows(SecurityException.class,
                () -> exporter.download(SCOPE, auditorToken, approved.exportId())).getMessage());
        var otherIssuer = new TrustedScope(ORG, CLIENT, ENGAGEMENT, "other-issuer");
        assertEquals("EXPORT_NOT_FOUND", assertThrows(IllegalArgumentException.class,
                () -> exporter.download(otherIssuer, leadToken, approved.exportId())).getMessage());
        sessions.revoke(leadToken);
        assertEquals("UNAUTHENTICATED", assertThrows(SecurityException.class,
                () -> exporter.download(SCOPE, leadToken, approved.exportId())).getMessage());
        assertEquals(1, reads.get());
    }

    @Test
    void rejectsMixedScopeUnfinalizedAndStaleSelectionsWithoutCreatingAnArtifact() {
        var valid = row(Finding.Status.FINALIZED, SCOPE, FINDING_ID, 7);
        var current = new AtomicReference<>(snapshot(List.of(valid)));
        var exporter = new FinalizedRemediationExport(tenants, (scope, requested) -> current.get(), CLOCK);
        var receipt = exporter.create(SCOPE, leadToken, List.of(REVISION));
        var original = exporter.download(SCOPE, leadToken, receipt.exportId()).bytes();

        var foreignId = UUID.randomUUID();
        var foreignScope = new TrustedScope(UUID.randomUUID(), CLIENT, ENGAGEMENT, SCOPE.issuerNamespace());
        current.set(snapshot(List.of(valid, row(Finding.Status.FINALIZED, foreignScope, foreignId, 2))));
        assertEquals("ACCESS_DENIED", assertThrows(SecurityException.class, () ->
                exporter.create(SCOPE, leadToken, List.of(REVISION, new FindingRevision(foreignId, 2)))).getMessage());

        var wrongEngagement = new TrustedScope(ORG, CLIENT, UUID.randomUUID(), SCOPE.issuerNamespace());
        current.set(snapshot(List.of(row(Finding.Status.FINALIZED, wrongEngagement, FINDING_ID, 7))));
        assertEquals("ACCESS_DENIED", assertThrows(SecurityException.class,
                () -> exporter.create(SCOPE, leadToken, List.of(REVISION))).getMessage());

        current.set(snapshot(List.of(row(Finding.Status.FINALIZED, SCOPE, FINDING_ID, 8))));
        assertRejected("STALE_FINDING_REVISION", exporter);

        current.set(snapshot(List.of(new SnapshotFinding(valid.finding(), valid.selection(),
                new FindingRevision(FINDING_ID, 6), METADATA))));
        assertRejected("STALE_EXPORT_METADATA", exporter);

        for (var status : List.of(Finding.Status.DRAFT, Finding.Status.IN_REVIEW, Finding.Status.WITHDRAWN)) {
            current.set(snapshot(List.of(row(status, SCOPE, FINDING_ID, 7))));
            assertRejected("FINDING_NOT_FINALIZED", exporter);
        }
        current.set(snapshot(List.of()));
        assertRejected("INCOMPLETE_EXPORT_SELECTION", exporter);

        var alternateLog = new SourceLogIdentity(ORG, CLIENT, ENGAGEMENT, SCOPE.issuerNamespace(), UUID.randomUUID());
        var link = new FindingSourceLink(valid.finding().identity(), alternateLog);
        current.set(snapshot(List.of(new SnapshotFinding(valid.finding(),
                new FindingSelection(valid.finding().identity(), List.of(link), List.of(ASSET)), REVISION, METADATA))));
        assertRejected("INCONSISTENT_FINDING_PROVENANCE", exporter);

        assertArrayEquals(original, exporter.download(SCOPE, leadToken, receipt.exportId()).bytes());
        assertEquals(receipt, exporter.download(SCOPE, leadToken, receipt.exportId()).receipt());
        assertEquals(List.of(LOG_ID), valid.finding().sourceLogIds());
        current.set(snapshot(List.of(valid)));
        for (int index = 1; index < 32; index++) exporter.create(SCOPE, leadToken, List.of(REVISION));
        assertEquals("EXPORT_CAPACITY", assertThrows(IllegalStateException.class,
                () -> exporter.create(SCOPE, leadToken, List.of(REVISION))).getMessage());
    }

    @Test
    void parallelDownloadsReturnTheSameBytesWithoutRereadingFindings() throws Exception {
        var reads = new AtomicInteger();
        var exporter = new FinalizedRemediationExport(tenants, (scope, requested) -> {
            reads.incrementAndGet();
            return snapshot(List.of(row(Finding.Status.FINALIZED, SCOPE, FINDING_ID, 7)));
        }, CLOCK);
        var receipt = exporter.create(SCOPE, leadToken, List.of(REVISION));
        var original = exporter.download(SCOPE, leadToken, receipt.exportId()).bytes();
        Callable<Void> download = () -> {
            var artifact = exporter.download(SCOPE, leadToken, receipt.exportId());
            assertArrayEquals(original, artifact.bytes());
            assertEquals(receipt, artifact.receipt());
            return null;
        };
        try (var pool = Executors.newFixedThreadPool(4)) {
            for (var future : pool.invokeAll(Collections.nCopies(16, download))) future.get();
        }
        assertEquals(1, reads.get());
    }

    private void assertRejected(String code, FinalizedRemediationExport exporter) {
        assertEquals(code, assertThrows(IllegalArgumentException.class,
                () -> exporter.create(SCOPE, leadToken, List.of(REVISION))).getMessage());
    }

    private static Snapshot snapshot(List<SnapshotFinding> rows) {
        return new Snapshot(SCOPE, "rescore-synthetic", TENANT, rows, ASSETS);
    }

    private static SnapshotFinding row(Finding.Status status, TrustedScope scope, UUID id, long revision) {
        var identity = new FindingIdentity(scope.organizationId(), scope.clientId(), id);
        var source = new SourceLogIdentity(scope.organizationId(), scope.clientId(),
                scope.engagementId(), scope.issuerNamespace(), LOG_ID);
        return new SnapshotFinding(new Finding(identity, PRIVATE_COPY, status, revision, List.of(LOG_ID)),
                new FindingSelection(identity, List.of(new FindingSourceLink(identity, source)), List.of(ASSET)),
                new FindingRevision(id, revision), METADATA);
    }
}
