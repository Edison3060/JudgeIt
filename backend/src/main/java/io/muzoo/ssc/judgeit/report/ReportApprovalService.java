package io.muzoo.ssc.judgeit.report;

import io.muzoo.ssc.judgeit.policy.AccessPolicy.Action;
import io.muzoo.ssc.judgeit.policy.AccessPolicy.Resource;
import io.muzoo.ssc.judgeit.report.ReportTemplate.Candidate;
import io.muzoo.ssc.judgeit.report.ReportTemplate.Outline;
import io.muzoo.ssc.judgeit.repository.ImportRepository.TrustedScope;
import io.muzoo.ssc.judgeit.security.SessionRegistry.Identity;
import io.muzoo.ssc.judgeit.security.TenantGuard;

import java.time.Clock;
import java.time.Instant;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public final class ReportApprovalService {
    private static final int MAX_REPORTS = 32;

    public record PreviewReceipt(UUID reportId, long revision, String html) {}

    public record ApprovalReceipt(UUID reportId, long revision, UUID reviewerId, Instant generatedAt) {}

    private record ReportKey(TrustedScope scope, UUID reportId) {}

    private record ReportRevision(long revision, ReportTemplate.Preview snapshot, ApprovalReceipt approval) {}

    private final TenantGuard tenants;
    private final ReportTemplate template;
    private final Clock clock;
    private final Map<ReportKey, ReportRevision> reports = new HashMap<>();

    public ReportApprovalService(TenantGuard tenants, Clock clock) {
        this.tenants = Objects.requireNonNull(tenants);
        this.template = new ReportTemplate(tenants);
        this.clock = Objects.requireNonNull(clock);
    }

    public synchronized PreviewReceipt saveDraft(TrustedScope scope, String sessionToken, UUID reportId,
                                                 long expectedRevision, Outline outline, List<Candidate> candidates) {
        var snapshot = template.assemble(scope, sessionToken, outline, candidates);
        var key = new ReportKey(scope, Objects.requireNonNull(reportId));
        var current = reports.get(key);
        if (current == null) {
            if (expectedRevision != 0) throw new IllegalStateException("REPORT_NOT_FOUND");
            if (reports.size() >= MAX_REPORTS) throw new IllegalStateException("REPORT_CAPACITY");
        } else {
            requireRevision(current, expectedRevision);
            if (current.approval() != null) throw new IllegalStateException("REPORT_ALREADY_APPROVED");
        }
        long revision = Math.incrementExact(expectedRevision);
        var html = ReportRenderService.renderPreview(snapshot);
        reports.put(key, new ReportRevision(revision, snapshot, null));
        return new PreviewReceipt(reportId, revision, html);
    }

    public synchronized PreviewReceipt preview(TrustedScope scope, String sessionToken, UUID reportId, long revision) {
        requireReviewer(scope, sessionToken);
        var state = requireReport(new ReportKey(scope, reportId), revision);
        return new PreviewReceipt(reportId, revision, ReportRenderService.renderPreview(state.snapshot()));
    }

    public synchronized ApprovalReceipt approve(TrustedScope scope, String sessionToken, UUID reportId, long revision) {
        var reviewer = requireReviewer(scope, sessionToken);
        var key = new ReportKey(scope, reportId);
        var state = requireReport(key, revision);
        if (state.approval() != null) return state.approval();
        var approval = new ApprovalReceipt(reportId, revision, reviewer.userId(), clock.instant());
        reports.put(key, new ReportRevision(revision, state.snapshot(), approval));
        return approval;
    }

    private Identity requireReviewer(TrustedScope scope, String sessionToken) {
        return tenants.requireIdentity(sessionToken, Action.APPROVE_REPORT,
                new Resource(scope.organizationId(), scope.clientId(), scope.engagementId(), false));
    }

    private ReportRevision requireReport(ReportKey key, long revision) {
        var state = reports.get(key);
        if (state == null) throw new IllegalStateException("REPORT_NOT_FOUND");
        requireRevision(state, revision);
        return state;
    }

    private static void requireRevision(ReportRevision state, long revision) {
        if (state.revision() != revision) throw new IllegalStateException("STALE_REPORT_REVISION");
    }
}
