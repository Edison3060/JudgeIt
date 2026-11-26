package io.muzoo.ssc.judgeit.report;

import io.muzoo.ssc.judgeit.domain.CvssAssessment;
import io.muzoo.ssc.judgeit.domain.Finding;
import io.muzoo.ssc.judgeit.domain.FindingIdentity;
import io.muzoo.ssc.judgeit.domain.FindingReference;
import io.muzoo.ssc.judgeit.domain.FindingSourceLink;
import io.muzoo.ssc.judgeit.domain.SourceLogIdentity;
import io.muzoo.ssc.judgeit.policy.AccessPolicy;
import io.muzoo.ssc.judgeit.report.ReportTemplate.Candidate;
import io.muzoo.ssc.judgeit.report.ReportTemplate.Outline;
import io.muzoo.ssc.judgeit.report.ReportTemplate.PublicationCopy;
import io.muzoo.ssc.judgeit.repository.ImportRepository.TrustedScope;
import io.muzoo.ssc.judgeit.security.SessionRegistry;
import io.muzoo.ssc.judgeit.security.TenantGuard;
import org.junit.jupiter.api.Test;
import org.w3c.dom.Document;
import org.xml.sax.InputSource;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.StringReader;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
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

        assertEquals("JudgeIt audit report", doc.getElementsByTagName("h1").item(0).getTextContent());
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
