package io.muzoo.ssc.judgeit.web.dto;

import io.muzoo.ssc.judgeit.domain.CvssAssessment;
import io.muzoo.ssc.judgeit.domain.FindingPriority.Level;
import io.muzoo.ssc.judgeit.scoring.CvssValidator;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;
import java.util.regex.Pattern;

public record RemediationTaskExport(
        UUID sourceFindingId, List<UUID> sourceLogIds, String assetRef,
        String cvssVersion, String cvssVector, String cvssNomenclature,
        BigDecimal cvssBaseScore, BigDecimal cvssScore, CvssAssessment.Severity severity,
        Level priority, String priorityRationale, String remediationGuidance,
        String sourceEventAt, String dueAt, String policyVersion, String timezone) {

    private static final CvssValidator CVSS = new CvssValidator();
    private static final Pattern POLICY_VERSION = Pattern.compile("[A-Za-z0-9._/-]{1,80}");
    private static final Pattern INSTANT = Pattern.compile("(?!0000)[0-9]{4}-[0-9]{2}-[0-9]{2}T.*Z");

    public RemediationTaskExport {
        sourceLogIds = List.copyOf(sourceLogIds);
    }

    public record Deadline(Instant sourceEventAt, Instant dueAt, String policyVersion, String timezone) {
        public Deadline {
            utc(sourceEventAt);
            utc(dueAt);
            if (dueAt.isBefore(sourceEventAt)) throw new IllegalArgumentException("INVALID_SLA_ORDER");
            if (policyVersion == null || !POLICY_VERSION.matcher(policyVersion).matches()) {
                throw new IllegalArgumentException("INVALID_SLA_POLICY");
            }
            if (timezone == null || timezone.length() > 80 || !ZoneId.getAvailableZoneIds().contains(timezone)) {
                throw new IllegalArgumentException("INVALID_SLA_TIMEZONE");
            }
        }
    }

    public record Metadata(CvssAssessment score, Level priority, String priorityRationale,
                           String remediationGuidance, Deadline deadline) {
        public Metadata {
            if (score == null) throw new IllegalArgumentException("MISSING_CVSS_ASSESSMENT");
            if (CVSS.parse(score.vector()).nomenclature() != score.nomenclature()) {
                throw new IllegalArgumentException("INCONSISTENT_CVSS_NOMENCLATURE");
            }
            if (priority == null) throw new IllegalArgumentException("MISSING_PRIORITY");
            requireText(priorityRationale, 500);
            requireText(remediationGuidance, 2000);
            if (deadline == null) throw new IllegalArgumentException("MISSING_SLA_DEADLINE");
        }
    }

    public static RemediationTaskExport project(UUID findingId, List<UUID> sourceLogIds, String assetRef, Metadata metadata) {
        var score = metadata.score();
        var deadline = metadata.deadline();
        return new RemediationTaskExport(findingId, sourceLogIds, assetRef,
                CvssAssessment.STANDARD_VERSION, score.vector(), score.nomenclature().label(), score.baseScore(),
                score.score(), score.severity(), metadata.priority(), metadata.priorityRationale(),
                metadata.remediationGuidance(), utc(deadline.sourceEventAt()), utc(deadline.dueAt()),
                deadline.policyVersion(), deadline.timezone());
    }

    public static String utc(Instant value) {
        if (value == null || !INSTANT.matcher(value.toString()).matches()) {
            throw new IllegalArgumentException("INVALID_EXPORT_TIMESTAMP");
        }
        return value.toString();
    }

    private static void requireText(String value, int limit) {
        if (value == null || value.isBlank() || value.length() > limit
                || value.codePoints().anyMatch(code -> Character.isISOControl(code)
                        || Character.getType(code) == Character.SURROGATE)) {
            throw new IllegalArgumentException("INVALID_EXPORT_DISCLOSURE_TEXT");
        }
    }
}
