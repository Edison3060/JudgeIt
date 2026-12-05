package io.muzoo.ssc.judgeit.report;

import io.muzoo.ssc.judgeit.domain.CvssAssessment;
import io.muzoo.ssc.judgeit.domain.Finding;
import io.muzoo.ssc.judgeit.domain.FindingIdentity;
import io.muzoo.ssc.judgeit.domain.FindingReference;
import io.muzoo.ssc.judgeit.domain.FindingSourceLink;
import io.muzoo.ssc.judgeit.domain.SourceLogIdentity;
import io.muzoo.ssc.judgeit.policy.AccessPolicy.Action;
import io.muzoo.ssc.judgeit.policy.AccessPolicy.Resource;
import io.muzoo.ssc.judgeit.repository.ImportRepository.TrustedScope;
import io.muzoo.ssc.judgeit.security.TenantGuard;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public final class ReportTemplate {
    static final int MAX_FINDINGS = 50;
    private static final int MAX_REFERENCES = 10;
    private static final int MAX_SOURCE_LINKS = 50;

    public record Outline(String methodology, String executiveSummary, String scope, String limitations) {
        public Outline {
            methodology = text(methodology, 2_000);
            executiveSummary = text(executiveSummary, 2_000);
            scope = text(scope, 1_000);
            limitations = text(limitations, 1_000);
        }
    }

    public record PublicationCopy(long findingRevision, String title, String summary) {
        public PublicationCopy {
            if (findingRevision < 1) throw invalidSnapshot();
            title = text(title, 256);
            summary = text(summary, 2_000);
        }
    }

    public record Candidate(TrustedScope scope, Finding finding, PublicationCopy copy,
                            CvssAssessment assessment, List<FindingReference> references,
                            List<FindingSourceLink> sourceLinks) {
        public Candidate {
            Objects.requireNonNull(scope);
            Objects.requireNonNull(finding);
            references = bounded(references, MAX_REFERENCES);
            sourceLinks = bounded(sourceLinks, MAX_SOURCE_LINKS);
        }
    }

    record Row(FindingIdentity identity, PublicationCopy copy, CvssAssessment.Severity severity,
               List<FindingReference> references, List<SourceLogIdentity> provenance) {}

    record Preview(Outline outline, List<Row> rows) {}

    private final TenantGuard tenants;

    public ReportTemplate(TenantGuard tenants) {
        this.tenants = Objects.requireNonNull(tenants);
    }

    Preview assemble(TrustedScope scope, String sessionToken, Outline outline, List<Candidate> candidates) {
        if (scope == null || outline == null) throw invalidSnapshot();
        tenants.require(sessionToken, Action.APPROVE_REPORT,
                new Resource(scope.organizationId(), scope.clientId(), scope.engagementId(), false));
        var rows = new ArrayList<Row>();
        var findingIds = new HashSet<UUID>();
        for (var candidate : bounded(candidates, MAX_FINDINGS)) {
            var finding = candidate.finding();
            var identity = finding.identity();
            if (!scope.equals(candidate.scope()) || !scope.organizationId().equals(identity.organizationId())
                    || !scope.clientId().equals(identity.clientId()) || !findingIds.add(identity.findingId())) {
                throw invalidSnapshot();
            }
            if (finding.status() != Finding.Status.FINALIZED || candidate.copy() == null) continue;
            if (finding.revision() != candidate.copy().findingRevision() || candidate.assessment() == null) {
                throw invalidSnapshot();
            }
            rows.add(new Row(identity, candidate.copy(), candidate.assessment().severity(),
                    candidate.references(), provenance(scope, candidate)));
        }
        return new Preview(outline, List.copyOf(rows));
    }

    private static List<SourceLogIdentity> provenance(TrustedScope scope, Candidate candidate) {
        var finding = candidate.finding();
        var ids = new HashSet<UUID>();
        var sources = new ArrayList<SourceLogIdentity>();
        for (var link : candidate.sourceLinks()) {
            var source = link.source();
            if (!finding.identity().equals(link.finding())
                    || !scope.engagementId().equals(source.engagementId())
                    || !scope.issuerNamespace().equals(source.issuerNamespace())
                    || !ids.add(source.sourceLogId())) {
                throw invalidSnapshot();
            }
            sources.add(source);
        }
        if (ids.isEmpty() || ids.size() != finding.sourceLogIds().size()
                || !ids.equals(new HashSet<>(finding.sourceLogIds()))) {
            throw invalidSnapshot();
        }
        return List.copyOf(sources);
    }

    private static <T> List<T> bounded(List<T> values, int size) {
        if (values == null || values.size() > size || values.stream().anyMatch(Objects::isNull)) {
            throw invalidSnapshot();
        }
        return List.copyOf(values);
    }

    private static String text(String value, int size) {
        if (value == null || value.length() > size || value.isBlank()
                || value.codePoints().anyMatch(ReportTemplate::unsupportedCharacter)) {
            throw invalidSnapshot();
        }
        return value;
    }

    private static boolean unsupportedCharacter(int codePoint) {
        return (Character.isISOControl(codePoint) && codePoint != '\n' && codePoint != '\r' && codePoint != '\t')
                || (codePoint >= Character.MIN_SURROGATE && codePoint <= Character.MAX_SURROGATE)
                || codePoint == 0xFFFE || codePoint == 0xFFFF;
    }

    private static IllegalArgumentException invalidSnapshot() {
        return new IllegalArgumentException("INVALID_REPORT_SNAPSHOT");
    }
}
