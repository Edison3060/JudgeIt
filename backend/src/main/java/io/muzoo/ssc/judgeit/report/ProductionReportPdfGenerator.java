package io.muzoo.ssc.judgeit.report;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.GregorianCalendar;
import java.util.List;

import io.muzoo.ssc.judgeit.service.ProductionFindingsService.FindingDetail;
import io.muzoo.ssc.judgeit.service.ProductionFindingsService.ReferenceView;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;
import org.springframework.stereotype.Component;

@Component
public class ProductionReportPdfGenerator {

    private static final int MAX_BYTES = 512 * 1024;
    private static final int MAX_PAGES = 40;
    private static final float FONT_SIZE = 10f;
    private static final int MAX_COLUMNS = 82;
    private static final int LINES_PER_PAGE = 52;

    public record ReportSections(
            String title,
            String engagementName,
            String executiveSummary,
            String scope,
            String methodology,
            String limitations,
            Instant generatedAt,
            List<FindingDetail> findings) {}

    public byte[] render(ReportSections sections) {
        List<String> lines = buildLines(sections);
        int pages = Math.max(1, Math.ceilDiv(lines.size(), LINES_PER_PAGE));
        if (pages > MAX_PAGES) {
            throw new IllegalStateException("REPORT_PDF_TOO_LARGE");
        }

        try (PDDocument document = new PDDocument()) {
            var metadata = document.getDocumentInformation();
            metadata.setTitle(sanitizeLine(sections.title()));
            metadata.setCreationDate(GregorianCalendar.from(sections.generatedAt().atZone(ZoneOffset.UTC)));
            PDType1Font font = new PDType1Font(Standard14Fonts.FontName.COURIER);

            for (int pageIndex = 0; pageIndex < pages; pageIndex++) {
                int start = pageIndex * LINES_PER_PAGE;
                int end = Math.min(start + LINES_PER_PAGE, lines.size());
                drawPage(document, font, lines.subList(start, end), pageIndex + 1, pages);
            }

            BoundedOutput output = new BoundedOutput();
            document.save(output);
            return output.toByteArray();
        } catch (IOException ex) {
            throw new IllegalStateException("REPORT_PDF_GENERATION_FAILED", ex);
        }
    }

    private static List<String> buildLines(ReportSections sections) {
        List<String> lines = new ArrayList<>();
        appendWrapped(lines, sections.title());
        appendWrapped(lines, "Engagement: " + sections.engagementName());
        appendWrapped(lines, "Generated (UTC): " + sections.generatedAt().toString());

        section(lines, "Executive Summary", sections.executiveSummary());
        section(lines, "Scope", sections.scope());
        section(lines, "Methodology", sections.methodology());
        section(lines, "Limitations", sections.limitations());

        lines.add("");
        appendWrapped(lines, "Finalized Findings (" + sections.findings().size() + ")");
        if (sections.findings().isEmpty()) {
            appendWrapped(lines, "No finalized findings recorded at report generation time.");
        }
        for (FindingDetail finding : sections.findings()) {
            lines.add("");
            String severity = finding.cvss() != null ? finding.cvss().severity() : "UNSCORED";
            appendWrapped(lines, severity + " | " + finding.title());
            appendWrapped(lines, "Status: " + finding.status() + " | Revision: " + finding.revision()
                    + " | Asset: " + finding.assetRef());
            if (finding.cvss() != null) {
                appendWrapped(lines, "CVSS v4.0: " + finding.cvss().score()
                        + " (" + finding.cvss().vector() + ")");
            }
            if (finding.priority() != null) {
                String rationale = finding.priorityRationale() == null ? "" : " - " + finding.priorityRationale();
                appendWrapped(lines, "Priority: " + finding.priority() + rationale);
            }
            if (finding.sla() != null) {
                appendWrapped(lines, "SLA Due (UTC): " + finding.sla().effectiveDueAt().toString());
            }
            appendWrapped(lines, "Description: " + finding.description());
            appendWrapped(lines, "Impact: " + finding.impact());
            appendWrapped(lines, "Remediation: " + finding.remediation());
            if (!finding.references().isEmpty()) {
                List<String> refs = finding.references().stream()
                        .map(ReferenceView::identifier)
                        .toList();
                appendWrapped(lines, "References: " + String.join(", ", refs));
            }
            if (!finding.sourceLogIds().isEmpty()) {
                List<String> sources = finding.sourceLogIds().stream().map(Object::toString).toList();
                appendWrapped(lines, "Source Evidence IDs: " + String.join(", ", sources));
            }
            if (lines.size() > MAX_PAGES * LINES_PER_PAGE) {
                throw new IllegalStateException("REPORT_PDF_TOO_LARGE");
            }
        }
        return lines;
    }

    private static void section(List<String> lines, String heading, String body) {
        lines.add("");
        appendWrapped(lines, heading);
        appendWrapped(lines, body);
    }

    private static void appendWrapped(List<String> output, String rawText) {
        String normalized = sanitizeText(rawText);
        for (String paragraph : normalized.split("\n", -1)) {
            int start = 0;
            while (paragraph.length() - start > MAX_COLUMNS) {
                int end = start + MAX_COLUMNS;
                int space = paragraph.lastIndexOf(' ', end);
                if (space > start) {
                    output.add(paragraph.substring(start, space));
                    start = space + 1;
                } else {
                    output.add(paragraph.substring(start, end));
                    start = end;
                }
            }
            output.add(paragraph.substring(start));
        }
    }

    private static String sanitizeText(String raw) {
        if (raw == null) {
            return "";
        }
        String replaced = raw
                .replace("\r\n", "\n")
                .replace('\r', '\n')
                .replace("\t", "    ")
                .replace('\u2014', '-')
                .replace('\u2013', '-')
                .replace('\u2192', '>')
                .replace('\u2018', '\'')
                .replace('\u2019', '\'')
                .replace('\u201C', '"')
                .replace('\u201D', '"');
        StringBuilder sb = new StringBuilder(replaced.length());
        for (int i = 0; i < replaced.length(); i++) {
            char c = replaced.charAt(i);
            if (c == '\n' || (c >= 32 && c <= 126)) {
                sb.append(c);
            } else {
                sb.append('?');
            }
        }
        return sb.toString();
    }

    private static String sanitizeLine(String raw) {
        return sanitizeText(raw).replace('\n', ' ').trim();
    }

    private static void drawPage(
            PDDocument document,
            PDType1Font font,
            List<String> lines,
            int pageNumber,
            int pages) throws IOException {
        PDPage page = new PDPage(PDRectangle.LETTER);
        document.addPage(page);
        try (PDPageContentStream stream = new PDPageContentStream(document, page)) {
            stream.beginText();
            stream.setFont(font, FONT_SIZE);
            stream.setLeading(13f);
            stream.newLineAtOffset(54f, 738f);
            for (String line : lines) {
                stream.showText(line);
                stream.newLine();
            }
            stream.endText();

            stream.beginText();
            stream.setFont(font, FONT_SIZE);
            stream.newLineAtOffset(54f, 38f);
            stream.showText("Page " + pageNumber + " of " + pages);
            stream.endText();
        }
    }

    private static final class BoundedOutput extends ByteArrayOutputStream {
        @Override
        public synchronized void write(int b) {
            requireSpace(1);
            super.write(b);
        }

        @Override
        public synchronized void write(byte[] b, int off, int len) {
            requireSpace(len);
            super.write(b, off, len);
        }

        private void requireSpace(int len) {
            if (len > MAX_BYTES - size()) {
                throw new IllegalStateException("REPORT_PDF_TOO_LARGE");
            }
        }
    }
}
