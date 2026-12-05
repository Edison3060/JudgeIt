package io.muzoo.ssc.judgeit.report;

import io.muzoo.ssc.judgeit.domain.CvssAssessment;
import io.muzoo.ssc.judgeit.domain.Finding;
import io.muzoo.ssc.judgeit.domain.FindingIdentity;
import io.muzoo.ssc.judgeit.domain.FindingReference;
import io.muzoo.ssc.judgeit.domain.FindingSourceLink;
import io.muzoo.ssc.judgeit.domain.SourceLogIdentity;
import io.muzoo.ssc.judgeit.policy.AccessPolicy.Principal;
import io.muzoo.ssc.judgeit.policy.AccessPolicy.Role;
import io.muzoo.ssc.judgeit.report.ReportTemplate.Candidate;
import io.muzoo.ssc.judgeit.report.ReportTemplate.Outline;
import io.muzoo.ssc.judgeit.report.ReportTemplate.PublicationCopy;
import io.muzoo.ssc.judgeit.repository.ImportRepository.TrustedScope;
import io.muzoo.ssc.judgeit.security.SessionRegistry;
import io.muzoo.ssc.judgeit.security.TenantGuard;
import io.muzoo.ssc.judgeit.web.ReportController;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.security.MessageDigest;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class ReportApprovalTest {
    private static final UUID REPORT_ID = id(4);
    private static final UUID REVIEWER = id(5);
    private static final UUID SOURCE_LOG_ID = id(6);
    private static final TrustedScope SCOPE = new TrustedScope(id(1), id(2), id(3), "synthetic");
    private static final Instant GENERATED_AT = Instant.parse("2026-11-27T02:00:00Z");
    private static final Outline OUTLINE = new Outline("Reviewed controls", "One finding",
            "Synthetic engagement", "No attachments");
    private static final Clock CLOCK = Clock.fixed(GENERATED_AT, ZoneOffset.UTC);

    private final SessionRegistry sessions = new SessionRegistry(CLOCK, Duration.ofMinutes(10));
    private final AtomicReference<Principal> membership = new AtomicReference<>(member(Role.LEAD_AUDITOR));
    private final String token = sessions.issue(new SessionRegistry.Identity(REVIEWER, SCOPE.organizationId())).token();
    private final ReportApprovalService service = new ReportApprovalService(
            new TenantGuard(sessions, actor -> REVIEWER.equals(actor) ? membership.get() : null), CLOCK);

    @Test
    void previewsAndApprovesTheExactSavedRevision() {
        var finding = candidate(7, "Approved title", "Client-safe detail");
        var preview = service.saveDraft(SCOPE, token, REPORT_ID, 0, OUTLINE, List.of(finding));
        var reopened = service.preview(SCOPE, token, REPORT_ID, preview.revision());
        var approval = service.approve(SCOPE, token, REPORT_ID, preview.revision());

        assertEquals(1, preview.revision());
        assertEquals(preview, reopened);
        assertTrue(preview.html().contains("Approved title"));
        assertFalse(preview.html().contains("Raw private detail"));
        assertFalse(preview.html().contains(SOURCE_LOG_ID.toString()));
        assertEquals(new ReportApprovalService.ApprovalReceipt(REPORT_ID, 1, REVIEWER, GENERATED_AT), approval);
        assertEquals(approval, service.approve(SCOPE, token, REPORT_ID, 1));
        assertEquals(preview, service.preview(SCOPE, token, REPORT_ID, 1));
        assertEquals(List.of(SOURCE_LOG_ID), finding.finding().sourceLogIds());
    }

    @Test
    void rejectsStaleRevisionsAndChecksCurrentMembershipBeforeLookup() {
        var selected = List.of(candidate(7, "Approved title", "Client-safe detail"));
        service.saveDraft(SCOPE, token, REPORT_ID, 0, OUTLINE, selected);
        var latest = service.saveDraft(SCOPE, token, REPORT_ID, 1, OUTLINE, selected);
        var foreign = new TrustedScope(id(42), SCOPE.clientId(), SCOPE.engagementId(), SCOPE.issuerNamespace());
        var otherIssuer = new TrustedScope(SCOPE.organizationId(), SCOPE.clientId(), SCOPE.engagementId(), "other");

        assertEquals("STALE_REPORT_REVISION", assertThrows(IllegalStateException.class,
                () -> service.approve(SCOPE, token, REPORT_ID, 1)).getMessage());
        assertEquals("ACCESS_DENIED", assertThrows(SecurityException.class,
                () -> service.approve(foreign, token, REPORT_ID, 2)).getMessage());
        assertEquals("REPORT_NOT_FOUND", assertThrows(IllegalStateException.class,
                () -> service.approve(otherIssuer, token, REPORT_ID, 2)).getMessage());
        assertEquals("UNAUTHENTICATED", assertThrows(SecurityException.class,
                () -> service.approve(SCOPE, null, REPORT_ID, 2)).getMessage());

        membership.set(member(Role.AUDITOR));
        assertEquals("ACCESS_DENIED", assertThrows(SecurityException.class,
                () -> service.approve(SCOPE, token, REPORT_ID, 2)).getMessage());
        membership.set(member(Role.LEAD_AUDITOR));
        assertEquals(latest, service.preview(SCOPE, token, REPORT_ID, 2));

        var approval = service.approve(SCOPE, token, REPORT_ID, 2);
        assertEquals("REPORT_ALREADY_APPROVED", assertThrows(IllegalStateException.class,
                () -> service.saveDraft(SCOPE, token, REPORT_ID, 2, OUTLINE, selected)).getMessage());
        assertEquals(approval, service.approve(SCOPE, token, REPORT_ID, 2));
    }

    @Test
    void concurrentDraftEditAndApprovalCanOnlyCommitOneTransition() throws Exception {
        var selected = List.of(candidate(7, "Approved title", "Client-safe detail"));
        service.saveDraft(SCOPE, token, REPORT_ID, 0, OUTLINE, selected);
        var ready = new CountDownLatch(2);
        var start = new CountDownLatch(1);
        try (var workers = Executors.newFixedThreadPool(2)) {
            var edit = workers.submit(() -> {
                ready.countDown();
                assertTrue(start.await(5, TimeUnit.SECONDS));
                try {
                    return service.saveDraft(SCOPE, token, REPORT_ID, 1, OUTLINE, selected);
                } catch (IllegalStateException rejected) {
                    return rejected.getMessage();
                }
            });
            var approve = workers.submit(() -> {
                ready.countDown();
                assertTrue(start.await(5, TimeUnit.SECONDS));
                try {
                    return service.approve(SCOPE, token, REPORT_ID, 1);
                } catch (IllegalStateException rejected) {
                    return rejected.getMessage();
                }
            });
            assertTrue(ready.await(5, TimeUnit.SECONDS));
            start.countDown();
            var editResult = edit.get(5, TimeUnit.SECONDS);
            var approvalResult = approve.get(5, TimeUnit.SECONDS);
            if (editResult instanceof ReportApprovalService.PreviewReceipt updated) {
                assertEquals(2, updated.revision());
                assertEquals("STALE_REPORT_REVISION", approvalResult);
                assertEquals(updated, service.preview(SCOPE, token, REPORT_ID, 2));
            } else {
                assertEquals("REPORT_ALREADY_APPROVED", editResult);
                assertInstanceOf(ReportApprovalService.ApprovalReceipt.class, approvalResult);
                assertEquals(approvalResult, service.approve(SCOPE, token, REPORT_ID, 1));
            }
        }
    }

    @Test
    void streamsTheSameApprovedPdfWithDigestTimeAndPageNumbers() throws Exception {
        var findings = new ArrayList<Candidate>();
        for (int index = 0; index < 5; index++) {
            findings.add(candidate(10 + index, "Café observation " + index,
                    "This is reviewed public detail. ".repeat(50) + "Final marker " + index + "."));
        }
        var preview = service.saveDraft(SCOPE, token, REPORT_ID, 0, OUTLINE, findings);
        var approval = service.approve(SCOPE, token, REPORT_ID, preview.revision());
        var controller = new ReportController(service);
        var download = controller.download(SCOPE, token, REPORT_ID, approval.revision());
        var headers = download.headers();
        byte[] pdfBytes = bytes(download);
        var digest = Base64.getEncoder().encodeToString(MessageDigest.getInstance("SHA-256").digest(pdfBytes));

        assertTrue(preview.html().contains("Café observation 0"));
        assertEquals("sha-256=:" + digest + ":", headers.get("Content-Digest"));
        assertEquals("application/pdf", headers.get("Content-Type"));
        assertEquals("attachment; filename=\"judgeit-report-r1.pdf\"", headers.get("Content-Disposition"));
        assertEquals("private, no-store", headers.get("Cache-Control"));
        assertEquals("nosniff", headers.get("X-Content-Type-Options"));
        assertEquals(GENERATED_AT.toString(), headers.get("X-Report-Generated-At"));
        assertEquals(Integer.toString(pdfBytes.length), headers.get("Content-Length"));
        assertTrue(pdfBytes.length <= ReportPdfRenderer.MAX_BYTES);
        assertArrayEquals(pdfBytes, bytes(controller.download(SCOPE, token, REPORT_ID, approval.revision())));

        try (var pdf = Loader.loadPDF(pdfBytes)) {
            int pages = pdf.getNumberOfPages();
            String content = new PDFTextStripper().getText(pdf);
            assertTrue(pages > 1 && pages <= ReportPdfRenderer.MAX_PAGES);
            assertEquals(GENERATED_AT, pdf.getDocumentInformation().getCreationDate().toInstant());
            assertEquals("JudgeIt audit report", pdf.getDocumentInformation().getTitle());
            assertTrue(content.contains("HIGH | Café observation 0"));
            assertTrue(content.contains("Final marker 4."));
            assertTrue(content.contains("CWE-79"));
            assertTrue(content.contains("Page 1 of " + pages));
            assertTrue(content.contains("Page " + pages + " of " + pages));
            assertFalse(content.contains("Raw private detail"));
            assertFalse(content.contains(SOURCE_LOG_ID.toString()));
            assertFalse(content.contains("https://"));
            assertNull(pdf.getDocumentCatalog().getOpenAction());
            assertNull(pdf.getDocumentCatalog().getNames());
            for (var page : pdf.getPages()) {
                assertTrue(page.getAnnotations().isEmpty());
            }
        }
    }

    @Test
    void refusesToDownloadDraftStaleForeignAndNonLeadReports() throws Exception {
        var selected = List.of(candidate(7, "Approved title", "Client-safe detail"));
        var controller = new ReportController(service);
        service.saveDraft(SCOPE, token, REPORT_ID, 0, OUTLINE, selected);

        assertEquals("REPORT_NOT_APPROVED", assertThrows(IllegalStateException.class,
                () -> controller.download(SCOPE, token, REPORT_ID, 1)).getMessage());
        service.saveDraft(SCOPE, token, REPORT_ID, 1, OUTLINE, selected);
        service.approve(SCOPE, token, REPORT_ID, 2);
        assertEquals("STALE_REPORT_REVISION", assertThrows(IllegalStateException.class,
                () -> controller.download(SCOPE, token, REPORT_ID, 1)).getMessage());

        var foreignOrganization = new TrustedScope(id(20), SCOPE.clientId(), SCOPE.engagementId(), SCOPE.issuerNamespace());
        var foreignEngagement = new TrustedScope(SCOPE.organizationId(), SCOPE.clientId(), id(21), SCOPE.issuerNamespace());
        assertEquals("ACCESS_DENIED", assertThrows(SecurityException.class,
                () -> controller.download(foreignOrganization, token, REPORT_ID, 2)).getMessage());
        assertEquals("ACCESS_DENIED", assertThrows(SecurityException.class,
                () -> controller.download(foreignEngagement, token, REPORT_ID, 2)).getMessage());

        for (Role role : List.of(Role.AUDITOR, Role.CLIENT_VIEWER)) {
            membership.set(member(role));
            assertEquals("ACCESS_DENIED", assertThrows(SecurityException.class,
                    () -> controller.download(SCOPE, token, REPORT_ID, 2)).getMessage());
        }
        assertEquals("UNAUTHENTICATED", assertThrows(SecurityException.class,
                () -> controller.download(SCOPE, null, REPORT_ID, 2)).getMessage());
        membership.set(member(Role.LEAD_AUDITOR));
        assertTrue(bytes(controller.download(SCOPE, token, REPORT_ID, 2)).length > 0);
    }

    @Test
    void refusesOversizedAndUnsupportedCopiesWithoutApprovingOrExposingBytes() throws Exception {
        var findings = new ArrayList<Candidate>();
        for (int index = 0; index < 50; index++) {
            findings.add(candidate(100 + index, "Synthetic finding " + index, "x".repeat(2_000)));
        }
        var controller = new ReportController(service);
        var oversized = service.saveDraft(SCOPE, token, REPORT_ID, 0, OUTLINE, findings);

        assertEquals("REPORT_PDF_TOO_LARGE", assertThrows(IllegalStateException.class,
                () -> service.approve(SCOPE, token, REPORT_ID, 1)).getMessage());
        assertEquals("REPORT_NOT_APPROVED", assertThrows(IllegalStateException.class,
                () -> controller.download(SCOPE, token, REPORT_ID, 1)).getMessage());
        assertEquals(oversized, service.preview(SCOPE, token, REPORT_ID, 1));

        var unsupported = List.of(candidate(7, "Unmappable text", "Thai text: รายงาน"));
        service.saveDraft(SCOPE, token, REPORT_ID, 1, OUTLINE, unsupported);
        assertEquals("REPORT_PDF_UNSUPPORTED_TEXT", assertThrows(IllegalStateException.class,
                () -> service.approve(SCOPE, token, REPORT_ID, 2)).getMessage());
        assertEquals("REPORT_NOT_APPROVED", assertThrows(IllegalStateException.class,
                () -> controller.download(SCOPE, token, REPORT_ID, 2)).getMessage());

        service.saveDraft(SCOPE, token, REPORT_ID, 2, OUTLINE,
                List.of(candidate(7, "Approved title", "Client-safe detail")));
        var approval = service.approve(SCOPE, token, REPORT_ID, 3);
        assertEquals(3, approval.revision());
        assertTrue(bytes(controller.download(SCOPE, token, REPORT_ID, 3)).length > 0);
    }

    @Test
    void preventsOutputStreamMutationOfTheApprovedArtifact() throws Exception {
        service.saveDraft(SCOPE, token, REPORT_ID, 0, OUTLINE,
                List.of(candidate(7, "Approved title", "Client-safe detail")));
        service.approve(SCOPE, token, REPORT_ID, 1);
        var download = new ReportController(service).download(SCOPE, token, REPORT_ID, 1);
        var expected = bytes(download);

        download.writeTo(new OutputStream() {
            @Override
            public void write(int value) {
                fail("Expected a bounded byte buffer");
            }

            @Override
            public void write(byte[] buffer, int offset, int length) {
                Arrays.fill(buffer, offset, offset + length, (byte) 0);
            }
        });

        assertArrayEquals(expected, bytes(download));
    }

    private static byte[] bytes(ReportController.Download download) throws IOException {
        var output = new ByteArrayOutputStream();
        download.writeTo(output);
        return output.toByteArray();
    }

    private static Principal member(Role role) {
        return new Principal(SCOPE.organizationId(), role, Set.of(SCOPE.clientId()), Set.of(SCOPE.engagementId()));
    }

    private static Candidate candidate(int number, String title, String summary) {
        var findingId = new FindingIdentity(SCOPE.organizationId(), SCOPE.clientId(), id(number));
        var finding = new Finding(findingId, new Finding.DraftText(
                "Internal title", "Raw private detail", "Private impact", "Private notes"),
                Finding.Status.FINALIZED, 4, List.of(SOURCE_LOG_ID));
        var source = new SourceLogIdentity(SCOPE.organizationId(), SCOPE.clientId(),
                SCOPE.engagementId(), SCOPE.issuerNamespace(), SOURCE_LOG_ID);
        var assessment = new CvssAssessment(
                "CVSS:4.0/AV:N/AC:L/AT:N/PR:N/UI:N/VC:L/VI:L/VA:L/SC:N/SI:N/SA:N",
                CvssAssessment.Nomenclature.B, new BigDecimal("7.5"), new BigDecimal("7.5"), "fixture");
        var reference = new FindingReference(FindingReference.Type.CWE, "CWE-79",
                "https://cwe.mitre.org/data/definitions/79.html", LocalDate.of(2026, 11, 26));
        return new Candidate(SCOPE, finding, new PublicationCopy(4, title, summary), assessment,
                List.of(reference), List.of(new FindingSourceLink(findingId, source)));
    }

    private static UUID id(int number) {
        return new UUID(0, number);
    }
}
