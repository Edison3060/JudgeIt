package io.muzoo.ssc.rescore.service;

import java.math.BigDecimal;
import java.sql.Array;
import java.sql.Date;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Clock;
import java.time.DayOfWeek;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import io.muzoo.ssc.rescore.domain.CvssAssessment;
import io.muzoo.ssc.rescore.domain.EvidenceDisposition;
import io.muzoo.ssc.rescore.domain.Finding;
import io.muzoo.ssc.rescore.domain.FindingPriority;
import io.muzoo.ssc.rescore.domain.FindingReference;
import io.muzoo.ssc.rescore.scoring.CvssCalculator;
import io.muzoo.ssc.rescore.security.AuthenticatedUser;
import io.muzoo.ssc.rescore.web.exception.ApiErrorKind;
import io.muzoo.ssc.rescore.web.exception.ApiException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProductionFindingsService {

    public record CvssView(
            String standardVersion,
            String vector,
            String nomenclature,
            BigDecimal baseScore,
            BigDecimal score,
            String severity,
            String engine,
            long findingRevision,
            Instant recordedAt) {}

    public record ReferenceView(
            String type,
            String identifier,
            String source,
            String link,
            LocalDate verifiedOn) {}

    public record ReviewAuditEntry(
            long revision,
            UUID actorId,
            String priorStatus,
            String resultStatus,
            Instant recordedAt) {}

    public record PriorityAuditEntry(
            long findingRevision,
            String priorPriority,
            String priority,
            String rationale,
            UUID recordedBy,
            Instant recordedAt) {}

    public record SlaExtensionEntry(
            long revision,
            Instant priorDueAt,
            Instant dueAt,
            UUID actorId,
            String rationale,
            Instant recordedAt) {}

    public record SlaView(
            int policyVersion,
            String priority,
            String timezone,
            Instant startedAt,
            Instant originalDueAt,
            Instant effectiveDueAt,
            List<SlaExtensionEntry> extensions) {}

    public record SlaPolicyView(
            int version,
            String priority,
            String timeBasis,
            String timezone,
            int days) {}

    public record FindingSummary(
            UUID findingId,
            UUID engagementId,
            String title,
            String assetRef,
            String status,
            long revision,
            String priority,
            BigDecimal cvssScore,
            String severity,
            Instant effectiveDueAt,
            int sourceLogCount,
            int referenceCount,
            Instant createdAt,
            Instant updatedAt) {}

    public record FindingDetail(
            UUID findingId,
            UUID engagementId,
            String title,
            String assetRef,
            String description,
            String impact,
            String remediation,
            String status,
            long revision,
            String priority,
            String priorityRationale,
            List<UUID> sourceLogIds,
            CvssView cvss,
            List<ReferenceView> references,
            List<ReviewAuditEntry> reviewAudit,
            List<PriorityAuditEntry> priorityAudit,
            SlaView sla,
            UUID createdBy,
            Instant createdAt,
            Instant updatedAt) {}

    public record CreateFindingInput(
            String title,
            String assetRef,
            String description,
            String impact,
            String remediation,
            List<UUID> sourceLogIds,
            String cvssVector,
            String priority,
            String priorityRationale) {}

    public record UpdateFindingInput(
            String title,
            String assetRef,
            String description,
            String impact,
            String remediation,
            List<UUID> sourceLogIds) {}

    record EngagementRow(
            UUID clientId,
            UUID engagementId,
            String name,
            String issuerNamespace) {}

    private record FindingMeta(
            UUID clientId,
            UUID engagementId,
            String issuerNamespace,
            String status,
            long revision,
            String priority) {}

    private record SlaPolicySpec(
            int version,
            String priority,
            String timeBasis,
            String timezone,
            int days,
            Set<LocalDate> holidays) {}

    private final JdbcTemplate jdbc;
    private final CvssCalculator cvssCalculator = new CvssCalculator();
    private final Clock clock;

    @Autowired
    public ProductionFindingsService(JdbcTemplate jdbc) {
        this(jdbc, Clock.systemUTC());
    }

    ProductionFindingsService(JdbcTemplate jdbc, Clock clock) {
        this.jdbc = jdbc;
        this.clock = clock;
    }

    public List<FindingSummary> listFindings(AuthenticatedUser user, UUID engagementId) {
        EngagementRow eng = requireOwnedEngagement(user.organizationId(), engagementId);
        return jdbc.query(
                """
                SELECT f.finding_id,
                       f.engagement_id,
                       f.title,
                       f.asset_ref,
                       f.status,
                       f.revision,
                       f.priority,
                       cv.score AS cvss_score,
                       cv.severity AS cvss_severity,
                       COALESCE(
                           (SELECT ext.due_at
                            FROM sla_extensions ext
                            WHERE ext.organization_id = f.organization_id
                              AND ext.client_id = f.client_id
                              AND ext.finding_id = f.finding_id
                            ORDER BY ext.revision DESC
                            LIMIT 1),
                           sa.original_due_at
                       ) AS effective_due_at,
                       (SELECT count(*)
                        FROM finding_source_links fsl
                        WHERE fsl.organization_id = f.organization_id
                          AND fsl.client_id = f.client_id
                          AND fsl.finding_id = f.finding_id) AS source_log_count,
                       (SELECT count(*)
                        FROM finding_references fr
                        WHERE fr.organization_id = f.organization_id
                          AND fr.client_id = f.client_id
                          AND fr.finding_id = f.finding_id) AS reference_count,
                       f.created_at,
                       f.updated_at
                FROM findings f
                LEFT JOIN LATERAL (
                    SELECT c.score, c.severity
                    FROM finding_cvss c
                    WHERE c.organization_id = f.organization_id
                      AND c.client_id = f.client_id
                      AND c.finding_id = f.finding_id
                    ORDER BY c.finding_revision DESC
                    LIMIT 1
                ) cv ON TRUE
                LEFT JOIN sla_assignments sa
                  ON sa.organization_id = f.organization_id
                 AND sa.client_id = f.client_id
                 AND sa.finding_id = f.finding_id
                WHERE f.organization_id = ?
                  AND f.client_id = ?
                  AND f.engagement_id = ?
                  AND f.issuer_namespace = ?
                ORDER BY f.created_at DESC, f.finding_id ASC
                """,
                (rs, rowNum) -> {
                    Timestamp dueTs = rs.getTimestamp("effective_due_at");
                    return new FindingSummary(
                            rs.getObject("finding_id", UUID.class),
                            rs.getObject("engagement_id", UUID.class),
                            rs.getString("title"),
                            rs.getString("asset_ref"),
                            rs.getString("status"),
                            rs.getLong("revision"),
                            rs.getString("priority"),
                            rs.getBigDecimal("cvss_score"),
                            rs.getString("cvss_severity"),
                            dueTs == null ? null : dueTs.toInstant(),
                            rs.getInt("source_log_count"),
                            rs.getInt("reference_count"),
                            rs.getTimestamp("created_at").toInstant(),
                            rs.getTimestamp("updated_at").toInstant());
                },
                user.organizationId(),
                eng.clientId(),
                engagementId,
                eng.issuerNamespace());
    }

    public FindingDetail getFinding(AuthenticatedUser user, UUID engagementId, UUID findingId) {
        if (findingId == null) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        EngagementRow eng = requireOwnedEngagement(user.organizationId(), engagementId);
        return loadFindingDetail(user.organizationId(), eng, findingId);
    }

    @Transactional
    public FindingDetail createFinding(AuthenticatedUser user, UUID engagementId, CreateFindingInput input) {
        if (input == null) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        EngagementRow eng = requireOwnedEngagement(user.organizationId(), engagementId);
        String title = validateRequiredText(input.title(), 256);
        String assetRef = normalizeAssetRef(input.assetRef());
        String description = validateRequiredText(input.description(), 8000);
        String impact = validateRequiredText(input.impact(), 4000);
        String remediation = validateRequiredText(input.remediation(), 8000);
        List<UUID> sourceLogIds = normalizeAndVerifySourceLogs(user.organizationId(), eng, input.sourceLogIds());

        CvssAssessment assessment = null;
        if (input.cvssVector() != null && !input.cvssVector().isBlank()) {
            assessment = calculateCvss(input.cvssVector());
        }

        FindingPriority.Level derivedPriority = assessment == null ? null : toPriority(assessment.severity());
        FindingPriority.Level explicitPriority = parseOptionalPriority(input.priority());
        String priorityRationale = null;
        FindingPriority.Level initialPriority = derivedPriority;

        if (explicitPriority != null) {
            if (derivedPriority == null || explicitPriority != derivedPriority) {
                priorityRationale = validateRequiredText(input.priorityRationale(), 1000);
            } else if (input.priorityRationale() != null && !input.priorityRationale().isBlank()) {
                priorityRationale = validateRequiredText(input.priorityRationale(), 1000);
            }
            initialPriority = explicitPriority;
        }

        UUID findingId = UUID.randomUUID();
        Timestamp now = Timestamp.from(clock.instant().truncatedTo(ChronoUnit.SECONDS));

        jdbc.update(
                """
                INSERT INTO findings (
                    organization_id, client_id, finding_id, engagement_id, issuer_namespace,
                    title, asset_ref, description, impact, remediation,
                    status, revision, priority, priority_rationale, created_by, create_request_id,
                    created_at, updated_at
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, 'DRAFT', 1, ?, ?, ?, ?, ?, ?)
                """,
                user.organizationId(),
                eng.clientId(),
                findingId,
                engagementId,
                eng.issuerNamespace(),
                title,
                assetRef,
                description,
                impact,
                remediation,
                initialPriority == null ? null : initialPriority.name(),
                priorityRationale,
                user.userId(),
                UUID.randomUUID(),
                now,
                now);

        for (UUID sourceLogId : sourceLogIds) {
            insertSourceLinkAndMarkLinked(user.organizationId(), eng, findingId, sourceLogId, user.userId(), now);
        }

        if (assessment != null) {
            insertCvssRow(user.organizationId(), eng, findingId, 1L, assessment, user.userId(), now);
        }

        if (priorityRationale != null && initialPriority != null) {
            jdbc.update(
                    """
                    INSERT INTO finding_priority_audit (
                        organization_id, client_id, finding_id, engagement_id, issuer_namespace,
                        finding_revision, prior_priority, priority, rationale, recorded_by, recorded_at
                    ) VALUES (?, ?, ?, ?, ?, 1, NULL, ?, ?, ?, ?)
                    """,
                    user.organizationId(),
                    eng.clientId(),
                    findingId,
                    engagementId,
                    eng.issuerNamespace(),
                    initialPriority.name(),
                    priorityRationale,
                    user.userId(),
                    now);
        }

        return loadFindingDetail(user.organizationId(), eng, findingId);
    }

    @Transactional
    public FindingDetail updateDraftFinding(
            AuthenticatedUser user,
            UUID engagementId,
            UUID findingId,
            UpdateFindingInput input) {
        if (findingId == null || input == null) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        EngagementRow eng = requireOwnedEngagement(user.organizationId(), engagementId);
        FindingMeta meta = requireFindingMeta(user.organizationId(), eng, findingId);
        if (!Finding.Status.DRAFT.name().equals(meta.status())) {
            throw new ApiException(ApiErrorKind.CONFLICT);
        }

        String title = validateRequiredText(input.title(), 256);
        String assetRef = normalizeAssetRef(input.assetRef());
        String description = validateRequiredText(input.description(), 8000);
        String impact = validateRequiredText(input.impact(), 4000);
        String remediation = validateRequiredText(input.remediation(), 8000);

        Timestamp now = Timestamp.from(clock.instant().truncatedTo(ChronoUnit.SECONDS));
        jdbc.update(
                """
                UPDATE findings
                SET title = ?,
                    asset_ref = ?,
                    description = ?,
                    impact = ?,
                    remediation = ?,
                    revision = revision + 1,
                    updated_at = ?
                WHERE organization_id = ?
                  AND client_id = ?
                  AND finding_id = ?
                  AND status = 'DRAFT'
                """,
                title,
                assetRef,
                description,
                impact,
                remediation,
                now,
                user.organizationId(),
                eng.clientId(),
                findingId);

        if (input.sourceLogIds() != null) {
            List<UUID> desired = normalizeAndVerifySourceLogs(user.organizationId(), eng, input.sourceLogIds());
            Set<UUID> existing = new HashSet<>(jdbc.queryForList(
                    """
                    SELECT source_log_id
                    FROM finding_source_links
                    WHERE organization_id = ?
                      AND client_id = ?
                      AND finding_id = ?
                      AND engagement_id = ?
                      AND issuer_namespace = ?
                    """,
                    UUID.class,
                    user.organizationId(),
                    eng.clientId(),
                    findingId,
                    engagementId,
                    eng.issuerNamespace()));

            Set<UUID> desiredSet = new HashSet<>(desired);
            for (UUID oldId : existing) {
                if (!desiredSet.contains(oldId)) {
                    jdbc.update(
                            """
                            DELETE FROM finding_source_links
                            WHERE organization_id = ?
                              AND client_id = ?
                              AND finding_id = ?
                              AND engagement_id = ?
                              AND issuer_namespace = ?
                              AND source_log_id = ?
                            """,
                            user.organizationId(),
                            eng.clientId(),
                            findingId,
                            engagementId,
                            eng.issuerNamespace(),
                            oldId);
                }
            }
            for (UUID newId : desired) {
                if (!existing.contains(newId)) {
                    insertSourceLinkAndMarkLinked(user.organizationId(), eng, findingId, newId, user.userId(), now);
                }
            }
        }

        return loadFindingDetail(user.organizationId(), eng, findingId);
    }

    @Transactional
    public FindingDetail recordCvss(
            AuthenticatedUser user,
            UUID engagementId,
            UUID findingId,
            String rawVector) {
        if (findingId == null || rawVector == null || rawVector.isBlank()) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        EngagementRow eng = requireOwnedEngagement(user.organizationId(), engagementId);
        FindingMeta meta = requireFindingMeta(user.organizationId(), eng, findingId);
        if (!"DRAFT".equals(meta.status()) && !"IN_REVIEW".equals(meta.status())) {
            throw new ApiException(ApiErrorKind.CONFLICT);
        }

        CvssAssessment assessment = calculateCvss(rawVector);
        long nextRevision = meta.revision() + 1;
        String resolvedPriority = meta.priority() != null
                ? meta.priority()
                : toPriority(assessment.severity()).name();
        Timestamp now = Timestamp.from(clock.instant().truncatedTo(ChronoUnit.SECONDS));

        jdbc.update(
                """
                UPDATE findings
                SET revision = ?,
                    priority = ?,
                    updated_at = ?
                WHERE organization_id = ?
                  AND client_id = ?
                  AND finding_id = ?
                """,
                nextRevision,
                resolvedPriority,
                now,
                user.organizationId(),
                eng.clientId(),
                findingId);

        insertCvssRow(user.organizationId(), eng, findingId, nextRevision, assessment, user.userId(), now);
        return loadFindingDetail(user.organizationId(), eng, findingId);
    }

    @Transactional
    public FindingDetail addReference(
            AuthenticatedUser user,
            UUID engagementId,
            UUID findingId,
            String rawType,
            String rawIdentifier) {
        if (findingId == null || rawType == null || rawIdentifier == null) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        EngagementRow eng = requireOwnedEngagement(user.organizationId(), engagementId);
        FindingMeta meta = requireFindingMeta(user.organizationId(), eng, findingId);
        if (!"DRAFT".equals(meta.status()) && !"IN_REVIEW".equals(meta.status())) {
            throw new ApiException(ApiErrorKind.CONFLICT);
        }

        final FindingReference reference;
        try {
            FindingReference.Type type = FindingReference.Type.valueOf(rawType.trim().toUpperCase(Locale.ROOT));
            String identifier = rawIdentifier.trim().toUpperCase(Locale.ROOT);
            String link = canonicalReferenceLink(type, identifier);
            reference = new FindingReference(type, identifier, link, LocalDate.now(clock));
        } catch (IllegalArgumentException invalid) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }

        Long existingCount = jdbc.queryForObject(
                """
                SELECT count(*)
                FROM finding_references
                WHERE organization_id = ?
                  AND client_id = ?
                  AND finding_id = ?
                  AND reference_type = ?
                  AND identifier = ?
                """,
                Long.class,
                user.organizationId(),
                eng.clientId(),
                findingId,
                reference.type().name(),
                reference.identifier());
        if (existingCount != null && existingCount > 0) {
            throw new ApiException(ApiErrorKind.CONFLICT);
        }

        jdbc.update(
                """
                INSERT INTO finding_references (
                    organization_id, client_id, finding_id, engagement_id, issuer_namespace,
                    finding_revision, reference_type, identifier, link, verified_on, recorded_by
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """,
                user.organizationId(),
                eng.clientId(),
                findingId,
                engagementId,
                eng.issuerNamespace(),
                meta.revision(),
                reference.type().name(),
                reference.identifier(),
                reference.link(),
                Date.valueOf(reference.verifiedOn()),
                user.userId());

        return loadFindingDetail(user.organizationId(), eng, findingId);
    }

    @Transactional
    public FindingDetail overridePriority(
            AuthenticatedUser user,
            UUID engagementId,
            UUID findingId,
            String rawPriority,
            String rawRationale) {
        if (findingId == null || rawPriority == null || rawPriority.isBlank()) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        EngagementRow eng = requireOwnedEngagement(user.organizationId(), engagementId);
        FindingMeta meta = requireFindingMeta(user.organizationId(), eng, findingId);
        if (!"DRAFT".equals(meta.status()) && !"IN_REVIEW".equals(meta.status())) {
            throw new ApiException(ApiErrorKind.CONFLICT);
        }

        FindingPriority.Level targetPriority = parseRequiredPriority(rawPriority);
        String rationale = validateRequiredText(rawRationale, 1000);
        if (targetPriority.name().equals(meta.priority())) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }

        long nextRevision = meta.revision() + 1;
        Timestamp now = Timestamp.from(clock.instant().truncatedTo(ChronoUnit.SECONDS));

        jdbc.update(
                """
                UPDATE findings
                SET revision = ?,
                    priority = ?,
                    priority_rationale = ?,
                    updated_at = ?
                WHERE organization_id = ?
                  AND client_id = ?
                  AND finding_id = ?
                """,
                nextRevision,
                targetPriority.name(),
                rationale,
                now,
                user.organizationId(),
                eng.clientId(),
                findingId);

        jdbc.update(
                """
                INSERT INTO finding_priority_audit (
                    organization_id, client_id, finding_id, engagement_id, issuer_namespace,
                    finding_revision, prior_priority, priority, rationale, recorded_by, recorded_at
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """,
                user.organizationId(),
                eng.clientId(),
                findingId,
                engagementId,
                eng.issuerNamespace(),
                nextRevision,
                meta.priority(),
                targetPriority.name(),
                rationale,
                user.userId(),
                now);

        return loadFindingDetail(user.organizationId(), eng, findingId);
    }

    @Transactional
    public FindingDetail transitionStatus(
            AuthenticatedUser user,
            UUID engagementId,
            UUID findingId,
            String rawTargetStatus) {
        if (findingId == null || rawTargetStatus == null || rawTargetStatus.isBlank()) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        final Finding.Status target;
        try {
            target = Finding.Status.valueOf(rawTargetStatus.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException invalid) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }

        EngagementRow eng = requireOwnedEngagement(user.organizationId(), engagementId);
        FindingMeta meta = requireFindingMeta(user.organizationId(), eng, findingId);
        String current = meta.status();

        boolean allowed = ("DRAFT".equals(current) && target == Finding.Status.IN_REVIEW)
                || ("IN_REVIEW".equals(current) && (target == Finding.Status.DRAFT
                        || target == Finding.Status.FINALIZED
                        || target == Finding.Status.WITHDRAWN));
        if (!allowed) {
            throw new ApiException(ApiErrorKind.CONFLICT);
        }

        Instant nowInstant = clock.instant().truncatedTo(ChronoUnit.SECONDS);
        Timestamp now = Timestamp.from(nowInstant);
        long nextRevision = meta.revision() + 1;
        String resolvedPriority = meta.priority();

        if (target == Finding.Status.FINALIZED) {
            List<String> severities = jdbc.queryForList(
                    """
                    SELECT severity
                    FROM finding_cvss
                    WHERE organization_id = ?
                      AND client_id = ?
                      AND finding_id = ?
                    ORDER BY finding_revision DESC
                    LIMIT 1
                    """,
                    String.class,
                    user.organizationId(),
                    eng.clientId(),
                    findingId);
            if (severities.isEmpty()) {
                throw new ApiException(ApiErrorKind.UNPROCESSABLE_ENTITY);
            }
            if (resolvedPriority == null) {
                resolvedPriority = toPriority(CvssAssessment.Severity.valueOf(severities.getFirst())).name();
            }
        }

        jdbc.update(
                """
                UPDATE findings
                SET status = ?,
                    revision = ?,
                    priority = ?,
                    updated_at = ?
                WHERE organization_id = ?
                  AND client_id = ?
                  AND finding_id = ?
                """,
                target.name(),
                nextRevision,
                resolvedPriority,
                now,
                user.organizationId(),
                eng.clientId(),
                findingId);

        jdbc.update(
                """
                INSERT INTO finding_review_audit (
                    organization_id, client_id, finding_id, engagement_id, issuer_namespace,
                    revision, actor_id, prior_status, result_status, recorded_at
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """,
                user.organizationId(),
                eng.clientId(),
                findingId,
                engagementId,
                eng.issuerNamespace(),
                nextRevision,
                user.userId(),
                current,
                target.name(),
                now);

        if (target == Finding.Status.FINALIZED) {
            SlaPolicySpec policy = requireLatestSlaPolicy(user.organizationId(), eng.clientId(), resolvedPriority);
            Instant originalDueAt = computeDueAt(nowInstant, policy).truncatedTo(ChronoUnit.SECONDS);
            jdbc.update(
                    """
                    INSERT INTO sla_assignments (
                        organization_id, client_id, finding_id, engagement_id, issuer_namespace,
                        policy_version, priority, timezone, started_at, original_due_at
                    ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                    """,
                    user.organizationId(),
                    eng.clientId(),
                    findingId,
                    engagementId,
                    eng.issuerNamespace(),
                    policy.version(),
                    policy.priority(),
                    policy.timezone(),
                    now,
                    Timestamp.from(originalDueAt));
        }

        return loadFindingDetail(user.organizationId(), eng, findingId);
    }

    @Transactional
    public FindingDetail extendSla(
            AuthenticatedUser user,
            UUID engagementId,
            UUID findingId,
            Instant rawDueAt,
            String rawRationale) {
        if (findingId == null || rawDueAt == null) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        String rationale = validateRequiredText(rawRationale, 1000);
        Instant requestedDueAt = rawDueAt.truncatedTo(ChronoUnit.SECONDS);

        EngagementRow eng = requireOwnedEngagement(user.organizationId(), engagementId);
        FindingMeta meta = requireFindingMeta(user.organizationId(), eng, findingId);
        if (!Finding.Status.FINALIZED.name().equals(meta.status())) {
            throw new ApiException(ApiErrorKind.CONFLICT);
        }

        List<Instant> originalDueList = jdbc.queryForList(
                """
                SELECT original_due_at
                FROM sla_assignments
                WHERE organization_id = ?
                  AND client_id = ?
                  AND finding_id = ?
                """,
                Instant.class,
                user.organizationId(),
                eng.clientId(),
                findingId);
        if (originalDueList.isEmpty()) {
            throw new ApiException(ApiErrorKind.CONFLICT);
        }

        List<SlaExtensionEntry> extensions = loadSlaExtensions(user.organizationId(), eng.clientId(), findingId);
        Instant currentDueAt = extensions.isEmpty()
                ? originalDueList.getFirst().truncatedTo(ChronoUnit.SECONDS)
                : extensions.getLast().dueAt().truncatedTo(ChronoUnit.SECONDS);
        if (!requestedDueAt.isAfter(currentDueAt)) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }

        long nextRevision = extensions.isEmpty() ? 1L : extensions.getLast().revision() + 1L;
        Timestamp now = Timestamp.from(clock.instant().truncatedTo(ChronoUnit.SECONDS));

        jdbc.update(
                """
                INSERT INTO sla_extensions (
                    organization_id, client_id, finding_id, revision,
                    prior_due_at, due_at, actor_id, rationale, recorded_at
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """,
                user.organizationId(),
                eng.clientId(),
                findingId,
                nextRevision,
                Timestamp.from(currentDueAt),
                Timestamp.from(requestedDueAt),
                user.userId(),
                rationale,
                now);

        return loadFindingDetail(user.organizationId(), eng, findingId);
    }

    public List<SlaPolicyView> listSlaPolicies(AuthenticatedUser user, UUID engagementId) {
        EngagementRow eng = requireOwnedEngagement(user.organizationId(), engagementId);
        return jdbc.query(
                """
                SELECT version, priority, time_basis, timezone, days
                FROM sla_policy_versions
                WHERE organization_id = ?
                  AND client_id = ?
                  AND version = (
                      SELECT COALESCE(MAX(version), 1)
                      FROM sla_policy_versions
                      WHERE organization_id = ? AND client_id = ?
                  )
                ORDER BY CASE priority
                    WHEN 'CRITICAL' THEN 1
                    WHEN 'HIGH' THEN 2
                    WHEN 'MEDIUM' THEN 3
                    ELSE 4
                END
                """,
                (rs, rowNum) -> new SlaPolicyView(
                        rs.getInt("version"),
                        rs.getString("priority"),
                        rs.getString("time_basis"),
                        rs.getString("timezone"),
                        rs.getInt("days")),
                user.organizationId(),
                eng.clientId(),
                user.organizationId(),
                eng.clientId());
    }

    List<FindingDetail> listFinalizedFindings(AuthenticatedUser user, EngagementRow eng) {
        List<UUID> finalizedIds = jdbc.queryForList(
                """
                SELECT finding_id
                FROM findings
                WHERE organization_id = ?
                  AND client_id = ?
                  AND engagement_id = ?
                  AND issuer_namespace = ?
                  AND status = 'FINALIZED'
                ORDER BY created_at ASC, finding_id ASC
                """,
                UUID.class,
                user.organizationId(),
                eng.clientId(),
                eng.engagementId(),
                eng.issuerNamespace());
        List<FindingDetail> details = new ArrayList<>(finalizedIds.size());
        for (UUID id : finalizedIds) {
            details.add(loadFindingDetail(user.organizationId(), eng, id));
        }
        return details;
    }

    EngagementRow requireOwnedEngagement(UUID organizationId, UUID engagementId) {
        if (engagementId == null) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        List<EngagementRow> rows = jdbc.query(
                """
                SELECT client_id, engagement_id, name, issuer_namespace
                FROM engagements
                WHERE organization_id = ? AND engagement_id = ?
                """,
                (rs, rowNum) -> new EngagementRow(
                        rs.getObject("client_id", UUID.class),
                        rs.getObject("engagement_id", UUID.class),
                        rs.getString("name"),
                        rs.getString("issuer_namespace")),
                organizationId,
                engagementId);
        if (rows.isEmpty()) {
            throw new ApiException(ApiErrorKind.NOT_FOUND);
        }
        return rows.getFirst();
    }

    private FindingDetail loadFindingDetail(UUID organizationId, EngagementRow eng, UUID findingId) {
        List<FindingDetail> rows = jdbc.query(
                """
                SELECT finding_id, engagement_id, title, asset_ref, description, impact, remediation,
                       status, revision, priority, priority_rationale, created_by, created_at, updated_at
                FROM findings
                WHERE organization_id = ?
                  AND client_id = ?
                  AND engagement_id = ?
                  AND issuer_namespace = ?
                  AND finding_id = ?
                """,
                (rs, rowNum) -> new FindingDetail(
                        rs.getObject("finding_id", UUID.class),
                        rs.getObject("engagement_id", UUID.class),
                        rs.getString("title"),
                        rs.getString("asset_ref"),
                        rs.getString("description"),
                        rs.getString("impact"),
                        rs.getString("remediation"),
                        rs.getString("status"),
                        rs.getLong("revision"),
                        rs.getString("priority"),
                        rs.getString("priority_rationale"),
                        List.of(),
                        null,
                        List.of(),
                        List.of(),
                        List.of(),
                        null,
                        rs.getObject("created_by", UUID.class),
                        rs.getTimestamp("created_at").toInstant(),
                        rs.getTimestamp("updated_at").toInstant()),
                organizationId,
                eng.clientId(),
                eng.engagementId(),
                eng.issuerNamespace(),
                findingId);
        if (rows.isEmpty()) {
            throw new ApiException(ApiErrorKind.NOT_FOUND);
        }
        FindingDetail base = rows.getFirst();

        List<UUID> sourceLogIds = jdbc.queryForList(
                """
                SELECT source_log_id
                FROM finding_source_links
                WHERE organization_id = ?
                  AND client_id = ?
                  AND finding_id = ?
                  AND engagement_id = ?
                  AND issuer_namespace = ?
                ORDER BY source_log_id ASC
                """,
                UUID.class,
                organizationId,
                eng.clientId(),
                findingId,
                eng.engagementId(),
                eng.issuerNamespace());

        List<CvssView> cvssList = jdbc.query(
                """
                SELECT standard_version, vector, nomenclature, base_score, score, severity, engine,
                       finding_revision, recorded_at
                FROM finding_cvss
                WHERE organization_id = ?
                  AND client_id = ?
                  AND finding_id = ?
                ORDER BY finding_revision DESC
                LIMIT 1
                """,
                (rs, rowNum) -> new CvssView(
                        rs.getString("standard_version"),
                        rs.getString("vector"),
                        rs.getString("nomenclature"),
                        rs.getBigDecimal("base_score"),
                        rs.getBigDecimal("score"),
                        rs.getString("severity"),
                        rs.getString("engine"),
                        rs.getLong("finding_revision"),
                        rs.getTimestamp("recorded_at").toInstant()),
                organizationId,
                eng.clientId(),
                findingId);

        List<ReferenceView> references = jdbc.query(
                """
                SELECT reference_type, identifier, source, link, verified_on
                FROM finding_references
                WHERE organization_id = ?
                  AND client_id = ?
                  AND finding_id = ?
                ORDER BY reference_type ASC, identifier ASC
                """,
                (rs, rowNum) -> new ReferenceView(
                        rs.getString("reference_type"),
                        rs.getString("identifier"),
                        rs.getString("source"),
                        rs.getString("link"),
                        rs.getDate("verified_on").toLocalDate()),
                organizationId,
                eng.clientId(),
                findingId);

        List<ReviewAuditEntry> reviewAudit = jdbc.query(
                """
                SELECT revision, actor_id, prior_status, result_status, recorded_at
                FROM finding_review_audit
                WHERE organization_id = ?
                  AND client_id = ?
                  AND finding_id = ?
                ORDER BY revision ASC
                """,
                (rs, rowNum) -> new ReviewAuditEntry(
                        rs.getLong("revision"),
                        rs.getObject("actor_id", UUID.class),
                        rs.getString("prior_status"),
                        rs.getString("result_status"),
                        rs.getTimestamp("recorded_at").toInstant()),
                organizationId,
                eng.clientId(),
                findingId);

        List<PriorityAuditEntry> priorityAudit = jdbc.query(
                """
                SELECT finding_revision, prior_priority, priority, rationale, recorded_by, recorded_at
                FROM finding_priority_audit
                WHERE organization_id = ?
                  AND client_id = ?
                  AND finding_id = ?
                ORDER BY finding_revision ASC
                """,
                (rs, rowNum) -> new PriorityAuditEntry(
                        rs.getLong("finding_revision"),
                        rs.getString("prior_priority"),
                        rs.getString("priority"),
                        rs.getString("rationale"),
                        rs.getObject("recorded_by", UUID.class),
                        rs.getTimestamp("recorded_at").toInstant()),
                organizationId,
                eng.clientId(),
                findingId);

        SlaView sla = loadSlaView(organizationId, eng.clientId(), findingId);

        return new FindingDetail(
                base.findingId(),
                base.engagementId(),
                base.title(),
                base.assetRef(),
                base.description(),
                base.impact(),
                base.remediation(),
                base.status(),
                base.revision(),
                base.priority(),
                base.priorityRationale(),
                List.copyOf(sourceLogIds),
                cvssList.isEmpty() ? null : cvssList.getFirst(),
                List.copyOf(references),
                List.copyOf(reviewAudit),
                List.copyOf(priorityAudit),
                sla,
                base.createdBy(),
                base.createdAt(),
                base.updatedAt());
    }

    private SlaView loadSlaView(UUID organizationId, UUID clientId, UUID findingId) {
        List<SlaView> rows = jdbc.query(
                """
                SELECT policy_version, priority, timezone, started_at, original_due_at
                FROM sla_assignments
                WHERE organization_id = ?
                  AND client_id = ?
                  AND finding_id = ?
                """,
                (rs, rowNum) -> new SlaView(
                        rs.getInt("policy_version"),
                        rs.getString("priority"),
                        rs.getString("timezone"),
                        rs.getTimestamp("started_at").toInstant(),
                        rs.getTimestamp("original_due_at").toInstant(),
                        rs.getTimestamp("original_due_at").toInstant(),
                        List.of()),
                organizationId,
                clientId,
                findingId);
        if (rows.isEmpty()) {
            return null;
        }
        SlaView base = rows.getFirst();
        List<SlaExtensionEntry> extensions = loadSlaExtensions(organizationId, clientId, findingId);
        Instant effectiveDue = extensions.isEmpty()
                ? base.originalDueAt()
                : extensions.getLast().dueAt();
        return new SlaView(
                base.policyVersion(),
                base.priority(),
                base.timezone(),
                base.startedAt(),
                base.originalDueAt(),
                effectiveDue,
                List.copyOf(extensions));
    }

    private List<SlaExtensionEntry> loadSlaExtensions(UUID organizationId, UUID clientId, UUID findingId) {
        return jdbc.query(
                """
                SELECT revision, prior_due_at, due_at, actor_id, rationale, recorded_at
                FROM sla_extensions
                WHERE organization_id = ?
                  AND client_id = ?
                  AND finding_id = ?
                ORDER BY revision ASC
                """,
                (rs, rowNum) -> new SlaExtensionEntry(
                        rs.getLong("revision"),
                        rs.getTimestamp("prior_due_at").toInstant(),
                        rs.getTimestamp("due_at").toInstant(),
                        rs.getObject("actor_id", UUID.class),
                        rs.getString("rationale"),
                        rs.getTimestamp("recorded_at").toInstant()),
                organizationId,
                clientId,
                findingId);
    }

    private FindingMeta requireFindingMeta(UUID organizationId, EngagementRow eng, UUID findingId) {
        List<FindingMeta> rows = jdbc.query(
                """
                SELECT client_id, engagement_id, issuer_namespace, status, revision, priority
                FROM findings
                WHERE organization_id = ?
                  AND client_id = ?
                  AND engagement_id = ?
                  AND issuer_namespace = ?
                  AND finding_id = ?
                """,
                (rs, rowNum) -> new FindingMeta(
                        rs.getObject("client_id", UUID.class),
                        rs.getObject("engagement_id", UUID.class),
                        rs.getString("issuer_namespace"),
                        rs.getString("status"),
                        rs.getLong("revision"),
                        rs.getString("priority")),
                organizationId,
                eng.clientId(),
                eng.engagementId(),
                eng.issuerNamespace(),
                findingId);
        if (rows.isEmpty()) {
            throw new ApiException(ApiErrorKind.NOT_FOUND);
        }
        return rows.getFirst();
    }

    private List<UUID> normalizeAndVerifySourceLogs(UUID organizationId, EngagementRow eng, List<UUID> rawIds) {
        if (rawIds == null || rawIds.isEmpty()) {
            return List.of();
        }
        if (rawIds.size() > 100) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        Set<UUID> unique = new LinkedHashSet<>();
        for (UUID id : rawIds) {
            if (id == null || !unique.add(id)) {
                throw new ApiException(ApiErrorKind.BAD_REQUEST);
            }
            Long exists = jdbc.queryForObject(
                    """
                    SELECT count(*)
                    FROM source_logs
                    WHERE organization_id = ?
                      AND client_id = ?
                      AND engagement_id = ?
                      AND issuer_namespace = ?
                      AND source_log_id = ?
                    """,
                    Long.class,
                    organizationId,
                    eng.clientId(),
                    eng.engagementId(),
                    eng.issuerNamespace(),
                    id);
            if (exists == null || exists == 0) {
                throw new ApiException(ApiErrorKind.BAD_REQUEST);
            }
        }
        return List.copyOf(unique);
    }

    private void insertSourceLinkAndMarkLinked(
            UUID organizationId,
            EngagementRow eng,
            UUID findingId,
            UUID sourceLogId,
            UUID actorId,
            Timestamp now) {
        jdbc.update(
                """
                INSERT INTO finding_source_links (
                    organization_id, client_id, finding_id, engagement_id, issuer_namespace, source_log_id
                ) VALUES (?, ?, ?, ?, ?, ?)
                """,
                organizationId,
                eng.clientId(),
                findingId,
                eng.engagementId(),
                eng.issuerNamespace(),
                sourceLogId);

        Integer nextRevision = jdbc.queryForObject(
                """
                SELECT COALESCE(MAX(revision), 0) + 1
                FROM evidence_dispositions
                WHERE organization_id = ?
                  AND client_id = ?
                  AND engagement_id = ?
                  AND issuer_namespace = ?
                  AND source_log_id = ?
                """,
                Integer.class,
                organizationId,
                eng.clientId(),
                eng.engagementId(),
                eng.issuerNamespace(),
                sourceLogId);
        int rev = nextRevision == null ? 1 : nextRevision;
        jdbc.update(
                """
                INSERT INTO evidence_dispositions (
                    organization_id, client_id, engagement_id, issuer_namespace,
                    source_log_id, revision, disposition, actor_id, decided_at
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
                """,
                organizationId,
                eng.clientId(),
                eng.engagementId(),
                eng.issuerNamespace(),
                sourceLogId,
                rev,
                EvidenceDisposition.LINKED.name(),
                actorId,
                now);
    }

    private void insertCvssRow(
            UUID organizationId,
            EngagementRow eng,
            UUID findingId,
            long findingRevision,
            CvssAssessment assessment,
            UUID scoredBy,
            Timestamp now) {
        jdbc.update(
                """
                INSERT INTO finding_cvss (
                    organization_id, client_id, finding_id, engagement_id, issuer_namespace,
                    finding_revision, standard_version, vector, nomenclature,
                    base_score, score, severity, engine, scored_by, recorded_at
                ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                """,
                organizationId,
                eng.clientId(),
                findingId,
                eng.engagementId(),
                eng.issuerNamespace(),
                findingRevision,
                CvssAssessment.STANDARD_VERSION,
                assessment.vector(),
                assessment.nomenclature().name(),
                assessment.baseScore(),
                assessment.score(),
                assessment.severity().name(),
                assessment.engine(),
                scoredBy,
                now);
    }

    private CvssAssessment calculateCvss(String rawVector) {
        try {
            return cvssCalculator.calculate(rawVector.trim());
        } catch (IllegalArgumentException invalid) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
    }

    private SlaPolicySpec requireLatestSlaPolicy(UUID organizationId, UUID clientId, String priority) {
        List<SlaPolicySpec> rows = jdbc.query(
                """
                SELECT version, priority, time_basis, timezone, days, holidays
                FROM sla_policy_versions
                WHERE organization_id = ?
                  AND client_id = ?
                  AND priority = ?
                ORDER BY version DESC
                LIMIT 1
                """,
                (rs, rowNum) -> new SlaPolicySpec(
                        rs.getInt("version"),
                        rs.getString("priority"),
                        rs.getString("time_basis"),
                        rs.getString("timezone"),
                        rs.getInt("days"),
                        readHolidayDates(rs.getArray("holidays"))),
                organizationId,
                clientId,
                priority);
        if (rows.isEmpty()) {
            throw new ApiException(ApiErrorKind.UNPROCESSABLE_ENTITY);
        }
        return rows.getFirst();
    }

    private static Set<LocalDate> readHolidayDates(Array sqlArray) throws SQLException {
        if (sqlArray == null) {
            return Set.of();
        }
        Object raw = sqlArray.getArray();
        if (!(raw instanceof Date[] dates)) {
            return Set.of();
        }
        Set<LocalDate> out = new HashSet<>();
        for (Date d : dates) {
            if (d != null) {
                out.add(d.toLocalDate());
            }
        }
        return out;
    }

    private static Instant computeDueAt(Instant startedAt, SlaPolicySpec policy) {
        if ("ELAPSED".equals(policy.timeBasis())) {
            return startedAt.plus(policy.days(), ChronoUnit.DAYS);
        }
        ZoneId zone = ZoneId.of(policy.timezone());
        ZonedDateTime cursor = startedAt.atZone(zone);
        int remaining = policy.days();
        while (remaining > 0) {
            cursor = cursor.plusDays(1);
            DayOfWeek dow = cursor.getDayOfWeek();
            if (dow != DayOfWeek.SATURDAY
                    && dow != DayOfWeek.SUNDAY
                    && !policy.holidays().contains(cursor.toLocalDate())) {
                remaining--;
            }
        }
        return cursor.toInstant();
    }

    private static FindingPriority.Level toPriority(CvssAssessment.Severity severity) {
        return switch (severity) {
            case CRITICAL -> FindingPriority.Level.CRITICAL;
            case HIGH -> FindingPriority.Level.HIGH;
            case MEDIUM -> FindingPriority.Level.MEDIUM;
            case LOW, NONE -> FindingPriority.Level.LOW;
        };
    }

    private static FindingPriority.Level parseOptionalPriority(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        return parseRequiredPriority(raw);
    }

    private static FindingPriority.Level parseRequiredPriority(String raw) {
        try {
            return FindingPriority.Level.valueOf(raw.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException invalid) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
    }

    private static String canonicalReferenceLink(FindingReference.Type type, String identifier) {
        return switch (type) {
            case CVE -> "https://www.cve.org/CVERecord?id=" + identifier;
            case CWE -> identifier.length() > 4
                    ? "https://cwe.mitre.org/data/definitions/" + identifier.substring(4) + ".html"
                    : "";
            case OWASP -> identifier.length() > 4
                    ? "https://owasp.org/Top10/" + identifier.substring(4) + "/"
                    : "";
        };
    }

    private static String normalizeAssetRef(String raw) {
        if (raw == null || raw.isBlank()) {
            return "unspecified";
        }
        String trimmed = raw.trim();
        if (trimmed.length() > 120) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        for (int i = 0; i < trimmed.length(); i++) {
            char c = trimmed.charAt(i);
            boolean allowed = (c >= 'A' && c <= 'Z')
                    || (c >= 'a' && c <= 'z')
                    || (c >= '0' && c <= '9')
                    || c == '.' || c == '_' || c == ':' || c == '-';
            if (!allowed) {
                throw new ApiException(ApiErrorKind.BAD_REQUEST);
            }
        }
        return trimmed;
    }

    private static String validateRequiredText(String raw, int maxLen) {
        if (raw == null) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        String trimmed = raw.trim();
        if (trimmed.isEmpty() || trimmed.length() > maxLen) {
            throw new ApiException(ApiErrorKind.BAD_REQUEST);
        }
        return trimmed;
    }
}
