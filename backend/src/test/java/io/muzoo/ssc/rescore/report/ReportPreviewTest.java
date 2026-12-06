package io.muzoo.ssc.rescore.report;

import io.muzoo.ssc.rescore.domain.CvssAssessment;
import io.muzoo.ssc.rescore.domain.Finding;
import io.muzoo.ssc.rescore.domain.FindingIdentity;
import io.muzoo.ssc.rescore.domain.FindingReference;
import io.muzoo.ssc.rescore.domain.FindingSourceLink;
import io.muzoo.ssc.rescore.domain.SourceLogIdentity;
import io.muzoo.ssc.rescore.policy.AccessPolicy;
import io.muzoo.ssc.rescore.report.ReportTemplate.Candidate;
import io.muzoo.ssc.rescore.report.ReportTemplate.Outline;
import io.muzoo.ssc.rescore.report.ReportTemplate.PublicationCopy;
import io.muzoo.ssc.rescore.repository.ImportRepository.TrustedScope;
import io.muzoo.ssc.rescore.security.SessionRegistry;
import io.muzoo.ssc.rescore.security.TenantGuard;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ReportPreviewTest {
    private static final TrustedScope SCOPE = new TrustedScope(id(1), id(2), id(3), "synthetic");
    private static final Outline OUTLINE = new Outline("Reviewed controls", "One finding",
            "Synthetic engagement", "No attachments supplied");
    private static final PublicationCopy COPY = new PublicationCopy(4, "Approved finding", "Client-safe copy");
    private static final CvssAssessment ASSESSMENT = new CvssAssessment(
            "CVSS:4.0/AV:N/AC:L/AT:N/PR:N/UI:N/VC:L/VI:L/VA:L/SC:N/SI:N/SA:N",
            CvssAssessment.Nomenclature.B, new BigDecimal("7.5"), new BigDecimal("7.5"), "fixture");
    private static final FindingReference REFERENCE = new FindingReference(FindingReference.Type.CWE,
            "CWE-79", "https://cwe.mitre.org/data/definitions/79.html", LocalDate.of(2026, 11, 26));

    private final SessionRegistry sessions = new SessionRegistry(Clock.systemUTC(), Duration.ofMinutes(5));
    private final String token = sessions.issue(new SessionRegistry.Identity(id(10), id(1))).token();

    @Test
    void assemblesExplicitCopyAndPreservesOriginalSourceKeyInternally() {
        Candidate candidate = candidate(SCOPE, 12, Finding.Status.FINALIZED, COPY);
        var preview = template(AccessPolicy.Role.LEAD_AUDITOR).assemble(SCOPE, token, OUTLINE, List.of(candidate));
        var row = preview.rows().getFirst();

        assertEquals(OUTLINE, preview.outline());
        assertEquals(candidate.finding().identity(), row.identity());
        assertEquals(COPY, row.copy());
        assertEquals(CvssAssessment.Severity.HIGH, row.severity());
        assertEquals(List.of(REFERENCE), row.references());
        assertEquals(List.of(candidate.sourceLinks().getFirst().source()), row.provenance());
        assertThrows(UnsupportedOperationException.class, () -> preview.rows().clear());
        assertEquals("Private source detail", candidate.finding().text().description());
    }

    @Test
    void omitsDraftReviewWithdrawnAndUnselectedFindings() {
        var result = template(AccessPolicy.Role.LEAD_AUDITOR).assemble(SCOPE, token, OUTLINE, List.of(
                candidate(SCOPE, 12, Finding.Status.DRAFT, COPY),
                candidate(SCOPE, 13, Finding.Status.IN_REVIEW, COPY),
                candidate(SCOPE, 14, Finding.Status.WITHDRAWN, COPY),
                candidate(SCOPE, 15, Finding.Status.FINALIZED, null)));

        assertTrue(result.rows().isEmpty());
    }

    @Test
    void deniesForeignScopesAndMembershipBeforeProcessingRows() {
        var lead = template(AccessPolicy.Role.LEAD_AUDITOR);
        var foreign = new TrustedScope(id(1), id(4), id(5), "synthetic");
        assertEquals("ACCESS_DENIED", assertThrows(SecurityException.class,
                () -> lead.assemble(foreign, token, OUTLINE, null)).getMessage());
        assertEquals("ACCESS_DENIED", assertThrows(SecurityException.class,
                () -> template(AccessPolicy.Role.CLIENT_VIEWER).assemble(SCOPE, token, OUTLINE, null)).getMessage());
        assertEquals("UNAUTHENTICATED", assertThrows(SecurityException.class,
                () -> lead.assemble(SCOPE, null, OUTLINE, null)).getMessage());
        assertInvalid(lead, candidate(foreign, 12, Finding.Status.FINALIZED, COPY));
        assertInvalid(lead, candidate(new TrustedScope(id(1), id(2), id(7), "synthetic"),
                12, Finding.Status.FINALIZED, COPY));
    }

    @Test
    void rejectsStaleSelectionAndMismatchedProvenance() {
        var lead = template(AccessPolicy.Role.LEAD_AUDITOR);
        assertInvalid(lead, candidate(SCOPE, 12, Finding.Status.FINALIZED,
                new PublicationCopy(3, "Stale title", "Stale copy")));
        var valid = candidate(SCOPE, 12, Finding.Status.FINALIZED, COPY);
        var foreignSource = new SourceLogIdentity(id(1), id(2), id(7), "synthetic", id(99));
        assertInvalid(lead, new Candidate(SCOPE, valid.finding(), COPY, ASSESSMENT, List.of(REFERENCE),
                List.of(new FindingSourceLink(valid.finding().identity(), foreignSource))));
        assertInvalid(lead, new Candidate(SCOPE, valid.finding(), COPY, ASSESSMENT, List.of(REFERENCE), List.of()));
        assertEquals(List.of(id(99)), valid.finding().sourceLogIds());
    }

    @Test
    void rendersBrandedOutlineAndAllowlistedFindingFields() throws Exception {
        var renderer = new ReportRenderService(template(AccessPolicy.Role.LEAD_AUDITOR));
        var html = renderer.renderPreview(SCOPE, token, OUTLINE,
                List.of(candidate(SCOPE, 12, Finding.Status.FINALIZED, COPY)));
        var doc = document(html);

        assertEquals("Rescore audit report", doc.getElementsByTagName("h1").item(0).getTextContent());
        var headings = doc.getElementsByTagName("h2");
        assertEquals(5, headings.getLength());
        assertEquals("Executive summary", headings.item(0).getTextContent());
        assertEquals("Scope", headings.item(1).getTextContent());
        assertEquals("Methodology", headings.item(2).getTextContent());
        assertEquals("Limitations", headings.item(3).getTextContent());
        assertEquals("Findings", headings.item(4).getTextContent());
        assertEquals("Approved finding", doc.getElementsByTagName("th").item(4).getTextContent());
        var cells = doc.getElementsByTagName("td");
        assertEquals("HIGH", cells.item(0).getTextContent());
        assertEquals("Client-safe copy", cells.item(1).getTextContent());
        assertEquals("CWE-79", cells.item(2).getTextContent());
        assertFalse(html.contains("Private source detail"));
        assertFalse(html.contains(id(99).toString()));
        assertFalse(html.contains(REFERENCE.link()));
    }

    @Test
    void displaysMarkupAsLiteralTextAndOmitsMissingAttachments() throws Exception {
        var renderer = new ReportRenderService(template(AccessPolicy.Role.LEAD_AUDITOR));
        var caption = "<strong>Example & 'quote'</strong>";
        var summary = "![attachment](https://example.invalid/photo.png) <img src='missing.png'>";
        var copy = new PublicationCopy(4, caption, summary);
        var outline = new Outline("<table>Methodology marker</table>", "Summary", "Scope", "Limitations");
        var html = renderer.renderPreview(SCOPE, token, outline,
                List.of(candidate(SCOPE, 12, Finding.Status.FINALIZED, copy)));
        var doc = document(html);

        assertEquals(caption, doc.getElementsByTagName("th").item(4).getTextContent());
        assertEquals(summary, doc.getElementsByTagName("td").item(1).getTextContent());
        assertEquals(1, doc.getElementsByTagName("table").getLength());
        assertEquals(0, doc.getElementsByTagName("strong").getLength());
        assertEquals(0, doc.getElementsByTagName("img").getLength());
        assertEquals(0, doc.getElementsByTagName("a").getLength());
    }

    @Test
    void rejectsOversizedAndInvalidTextBeforeRendering() {
        var renderer = new ReportRenderService(template(AccessPolicy.Role.LEAD_AUDITOR));
        var valid = candidate(SCOPE, 12, Finding.Status.FINALIZED, COPY);

        assertInvalidText(() -> new PublicationCopy(4, "a".repeat(257), "Copy"));
        assertInvalidText(() -> new PublicationCopy(4, "Title", "a".repeat(2001)));
        assertInvalidText(() -> new Outline("Methodology", "a".repeat(2001), "Scope", "Limits"));
        assertInvalidText(() -> new PublicationCopy(4, "Control" + (char) 0, "Copy"));
        assertInvalidText(() -> new PublicationCopy(4, "Surrogate" + (char) 0xD800, "Copy"));
        assertInvalidText(() -> new Candidate(SCOPE, valid.finding(), COPY, ASSESSMENT,
                Collections.nCopies(11, REFERENCE), valid.sourceLinks()));
        assertInvalidText(() -> renderer.renderPreview(SCOPE, token, OUTLINE,
                Collections.nCopies(51, valid)));

        assertTrue(renderer.renderPreview(SCOPE, token, OUTLINE, List.of(valid)).contains(COPY.title()));
    }

    private static void assertInvalidText(Executable attempt) {
        assertEquals("INVALID_REPORT_SNAPSHOT", assertThrows(IllegalArgumentException.class, attempt).getMessage());
    }

    private static Document document(String html) throws Exception {
        var factory = DocumentBuilderFactory.newInstance();
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_DTD, "");
        factory.setAttribute(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        return factory.newDocumentBuilder().parse(new InputSource(new StringReader(html)));
    }

    private void assertInvalid(ReportTemplate template, Candidate candidate) {
        assertEquals("INVALID_REPORT_SNAPSHOT", assertThrows(IllegalArgumentException.class,
                () -> template.assemble(SCOPE, token, OUTLINE, List.of(candidate))).getMessage());
    }

    private ReportTemplate template(AccessPolicy.Role role) {
        var membership = new AccessPolicy.Principal(id(1), role, Set.of(id(2)), Set.of(id(3)));
        return new ReportTemplate(new TenantGuard(sessions, user -> membership));
    }

    private static Candidate candidate(TrustedScope scope, int number, Finding.Status status, PublicationCopy copy) {
        var identity = new FindingIdentity(scope.organizationId(), scope.clientId(), id(number));
        var text = new Finding.DraftText("Internal title", "Private source detail", "Private impact", "Private notes");
        var finding = new Finding(identity, text, status, 4, List.of(id(99)));
        var source = new SourceLogIdentity(scope.organizationId(), scope.clientId(),
                scope.engagementId(), scope.issuerNamespace(), id(99));
        return new Candidate(scope, finding, copy, ASSESSMENT, List.of(REFERENCE),
                List.of(new FindingSourceLink(identity, source)));
    }

    private static UUID id(int number) {
        return new UUID(0, number);
    }
}
