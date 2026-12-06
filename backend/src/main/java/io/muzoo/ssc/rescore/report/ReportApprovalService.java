package io.muzoo.ssc.rescore.report;

import io.muzoo.ssc.rescore.policy.AccessPolicy.Action;
import io.muzoo.ssc.rescore.policy.AccessPolicy.Resource;
import io.muzoo.ssc.rescore.report.ReportTemplate.Candidate;
import io.muzoo.ssc.rescore.report.ReportTemplate.Outline;
import io.muzoo.ssc.rescore.repository.ImportRepository.TrustedScope;
import io.muzoo.ssc.rescore.security.SessionRegistry.Identity;
import io.muzoo.ssc.rescore.security.TenantGuard;

import java.io.IOException;
import java.io.OutputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Clock;
import java.time.Instant;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public final class ReportApprovalService {
    private static final int MAX_REPORTS = 32;

    public record PreviewReceipt(UUID reportId, long revision, String html) {}

    public record ApprovalReceipt(UUID reportId, long revision, UUID reviewerId, Instant generatedAt) {}

    public static final class ApprovedPdf {
        private final ApprovalReceipt receipt;
        private final byte[] bytes;
        private final String contentDigest;

        private ApprovedPdf(ApprovalReceipt receipt, byte[] bytes) {
            this.receipt = receipt;
            this.bytes = bytes;
            try {
                byte[] hash = MessageDigest.getInstance("SHA-256").digest(bytes);
                contentDigest = "sha-256=:" + Base64.getEncoder().encodeToString(hash) + ":";
            } catch (NoSuchAlgorithmException impossible) {
                throw new IllegalStateException("REPORT_DIGEST_UNAVAILABLE", impossible);
            }
        }

        public ApprovalReceipt receipt() {
            return receipt;
        }

        public int contentLength() {
            return bytes.length;
        }

        public String contentDigest() {
            return contentDigest;
        }

        public void writeTo(OutputStream output) throws IOException {
            output.write(bytes.clone());
        }
    }

    private record ReportKey(TrustedScope scope, UUID reportId) {}

    private record ReportRevision(long revision, ReportTemplate.Preview snapshot, ApprovedPdf approval) {}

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
        if (state.approval() != null) return state.approval().receipt();
        var receipt = new ApprovalReceipt(reportId, revision, reviewer.userId(), clock.instant());
        var pdf = new ApprovedPdf(receipt, ReportPdfRenderer.render(state.snapshot(), receipt.generatedAt()));
        reports.put(key, new ReportRevision(revision, state.snapshot(), pdf));
        return receipt;
    }

    public synchronized ApprovedPdf download(TrustedScope scope, String sessionToken, UUID reportId, long revision) {
        requireReviewer(scope, sessionToken);
        var state = requireReport(new ReportKey(scope, reportId), revision);
        if (state.approval() == null) throw new IllegalStateException("REPORT_NOT_APPROVED");
        return state.approval();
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
