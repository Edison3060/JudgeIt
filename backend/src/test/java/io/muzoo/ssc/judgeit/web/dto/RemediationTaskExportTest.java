package io.muzoo.ssc.judgeit.web.dto;

import io.muzoo.ssc.judgeit.domain.CvssAssessment;
import io.muzoo.ssc.judgeit.domain.FindingPriority.Level;
import io.muzoo.ssc.judgeit.web.dto.RemediationTaskExport.Deadline;
import io.muzoo.ssc.judgeit.web.dto.RemediationTaskExport.Metadata;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class RemediationTaskExportTest {
    private static final UUID FINDING = UUID.fromString("33333333-3333-4333-8333-333333333333");
    private static final UUID LOG = UUID.fromString("44444444-4444-4444-8444-444444444444");
    private static final String VECTOR = "CVSS:4.0/AV:N/AC:L/AT:N/PR:N/UI:N/VC:H/VI:H/VA:H/SC:N/SI:N/SA:N";
    private static final Instant START = Instant.parse("2026-11-28T02:00:00Z");
    private static final Instant DUE = Instant.parse("2026-12-01T12:00:00.123456789Z");
    private static final CvssAssessment SCORE = new CvssAssessment(VECTOR, CvssAssessment.Nomenclature.B,
            new BigDecimal("9.3"), new BigDecimal("9.3"), "synthetic");

    @Test
    void nativeJsonPreservesExactScorePriorityProvenanceAndDeadline() {
        var json = JsonMapper.builder().build();
        var logs = new ArrayList<>(List.of(LOG));
        var task = RemediationTaskExport.project(FINDING, logs, "synthetic:server-a",
                metadata(SCORE, new Deadline(START, DUE, "sla/7", "Asia/Bangkok")));
        logs.clear();

        var bytes = json.writeValueAsBytes(task);
        assertEquals(task, json.readValue(bytes, RemediationTaskExport.class));
        var decoded = json.readTree(bytes);
        assertEquals(FINDING.toString(), decoded.get("sourceFindingId").stringValue());
        assertEquals(LOG.toString(), decoded.get("sourceLogIds").get(0).stringValue());
        assertEquals("synthetic:server-a", decoded.get("assetRef").stringValue());
        assertEquals("4.0", decoded.get("cvssVersion").stringValue());
        assertEquals(VECTOR, decoded.get("cvssVector").stringValue());
        assertEquals("CVSS-B", decoded.get("cvssNomenclature").stringValue());
        assertEquals(new BigDecimal("9.3"), decoded.get("cvssBaseScore").decimalValue());
        assertEquals(new BigDecimal("9.3"), decoded.get("cvssScore").decimalValue());
        assertEquals("CRITICAL", decoded.get("severity").stringValue());
        assertEquals("HIGH", decoded.get("priority").stringValue());
        assertEquals("Isolated synthetic asset", decoded.get("priorityRationale").stringValue());
        assertEquals("Apply the approved configuration baseline", decoded.get("remediationGuidance").stringValue());
        assertEquals(START.toString(), decoded.get("sourceEventAt").stringValue());
        assertEquals(DUE.toString(), decoded.get("dueAt").stringValue());
        assertEquals("Asia/Bangkok", decoded.get("timezone").stringValue());
        assertEquals("sla/7", decoded.get("policyVersion").stringValue());
        assertFalse(decoded.has("engine"));
    }

    @Test
    void rejectsMissingScoreInvalidTimezoneAndMismatchedScoringMetadata() {
        var deadline = new Deadline(START, DUE, "sla/7", "Asia/Bangkok");
        var before = RemediationTaskExport.project(FINDING, List.of(LOG), "synthetic:server-a",
                metadata(SCORE, deadline));

        assertEquals("MISSING_CVSS_ASSESSMENT",
                assertThrows(IllegalArgumentException.class, () -> metadata(null, deadline)).getMessage());
        for (String badZone : List.of("+07:00", "Invalid/Zone", "")) {
            assertEquals("INVALID_SLA_TIMEZONE", assertThrows(IllegalArgumentException.class,
                    () -> new Deadline(START, DUE, "sla/7", badZone)).getMessage());
        }
        assertEquals("INVALID_SLA_ORDER", assertThrows(IllegalArgumentException.class,
                () -> new Deadline(DUE, START, "sla/7", "Asia/Bangkok")).getMessage());
        for (String outOfRange : List.of("0000-01-01T00:00:00Z", "+10000-01-01T00:00:00Z")) {
            assertEquals("INVALID_EXPORT_TIMESTAMP", assertThrows(IllegalArgumentException.class,
                    () -> RemediationTaskExport.utc(Instant.parse(outOfRange))).getMessage());
        }
        var inconsistent = new CvssAssessment(VECTOR, CvssAssessment.Nomenclature.BT,
                SCORE.baseScore(), SCORE.score(), "synthetic");
        assertEquals("INCONSISTENT_CVSS_NOMENCLATURE", assertThrows(IllegalArgumentException.class,
                () -> metadata(inconsistent, deadline)).getMessage());
        assertEquals(before, RemediationTaskExport.project(FINDING, List.of(LOG), "synthetic:server-a",
                metadata(SCORE, deadline)));
    }

    private static Metadata metadata(CvssAssessment score, Deadline deadline) {
        return new Metadata(score, Level.HIGH, "Isolated synthetic asset",
                "Apply the approved configuration baseline", deadline);
    }
}
