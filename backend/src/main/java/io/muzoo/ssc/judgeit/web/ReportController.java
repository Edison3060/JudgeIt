package io.muzoo.ssc.judgeit.web;

import io.muzoo.ssc.judgeit.report.ReportApprovalService;
import io.muzoo.ssc.judgeit.report.ReportApprovalService.ApprovedPdf;
import io.muzoo.ssc.judgeit.repository.ImportRepository.TrustedScope;

import java.io.IOException;
import java.io.OutputStream;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public final class ReportController {
    private final ReportApprovalService reports;

    public ReportController(ReportApprovalService reports) {
        this.reports = Objects.requireNonNull(reports);
    }

    public Download download(TrustedScope serverScope, String sessionToken, UUID reportId, long revision) {
        var pdf = reports.download(serverScope, sessionToken, reportId, revision);
        return new Download(pdf);
    }

    public static final class Download {
        private final ApprovedPdf pdf;

        private Download(ApprovedPdf pdf) {
            this.pdf = pdf;
        }

        public Map<String, String> headers() {
            return Map.of(
                    "Content-Type", "application/pdf",
                    "Content-Disposition", "attachment; filename=\"judgeit-report-r" + pdf.receipt().revision() + ".pdf\"",
                    "Content-Length", Integer.toString(pdf.contentLength()),
                    "Content-Digest", pdf.contentDigest(),
                    "Cache-Control", "private, no-store",
                    "X-Content-Type-Options", "nosniff",
                    "X-Report-Generated-At", pdf.receipt().generatedAt().toString());
        }

        public void writeTo(OutputStream output) throws IOException {
            pdf.writeTo(output);
        }
    }
}
