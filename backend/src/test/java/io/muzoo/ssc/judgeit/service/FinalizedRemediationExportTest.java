package io.muzoo.ssc.judgeit.service;

import io.muzoo.ssc.judgeit.domain.CvssAssessment;
import io.muzoo.ssc.judgeit.domain.Finding;
import io.muzoo.ssc.judgeit.domain.FindingIdentity;
import io.muzoo.ssc.judgeit.domain.FindingPriority.Level;
import io.muzoo.ssc.judgeit.domain.FindingSourceLink;
import io.muzoo.ssc.judgeit.domain.SourceLogIdentity;
import io.muzoo.ssc.judgeit.policy.AccessPolicy.Principal;
import io.muzoo.ssc.judgeit.policy.AccessPolicy.Role;
import io.muzoo.ssc.judgeit.repository.ImportRepository.TrustedScope;
import io.muzoo.ssc.judgeit.security.SessionRegistry;
import io.muzoo.ssc.judgeit.security.SessionRegistry.Identity;
import io.muzoo.ssc.judgeit.security.TenantGuard;
import io.muzoo.ssc.judgeit.service.FinalizedRemediationExport.FindingRevision;
import io.muzoo.ssc.judgeit.service.FinalizedRemediationExport.Snapshot;
import io.muzoo.ssc.judgeit.service.FinalizedRemediationExport.SnapshotFinding;
import io.muzoo.ssc.judgeit.service.RemediationExportService.AssetBinding;
import io.muzoo.ssc.judgeit.service.RemediationExportService.FindingSelection;
import io.muzoo.ssc.judgeit.service.RemediationExportService.Scope;
import io.muzoo.ssc.judgeit.web.dto.RemediationTaskExport.Deadline;
import io.muzoo.ssc.judgeit.web.dto.RemediationTaskExport.Metadata;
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
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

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
    private static final TrustedScope SCOPE = new TrustedScope(ORG, CLIENT, ENGAGEMENT, "plogit-synthetic");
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

    private static Snapshot snapshot(List<SnapshotFinding> rows) {
        return new Snapshot(SCOPE, "judgeit-synthetic", TENANT, rows, ASSETS);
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
