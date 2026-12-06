package io.muzoo.ssc.rescore.report;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.GregorianCalendar;
import java.util.List;

final class ReportPdfRenderer {
    static final int MAX_BYTES = 128 * 1024;
    static final int MAX_PAGES = 20;
    private static final float FONT_SIZE = 10;
    private static final int MAX_COLUMNS = 82;
    private static final int LINES_PER_PAGE = 52;

    private ReportPdfRenderer() {}

    static byte[] render(ReportTemplate.Preview snapshot, Instant generatedAt) {
        var lines = lines(snapshot);
        int pages = Math.ceilDiv(lines.size(), LINES_PER_PAGE);
        if (pages > MAX_PAGES) throw tooLarge();

        try (var document = new PDDocument()) {
            var metadata = document.getDocumentInformation();
            metadata.setTitle("Rescore audit report");
            metadata.setCreationDate(GregorianCalendar.from(generatedAt.atZone(ZoneOffset.UTC)));
            var font = new PDType1Font(Standard14Fonts.FontName.COURIER);
            for (int pageIndex = 0; pageIndex < pages; pageIndex++) {
                int start = pageIndex * LINES_PER_PAGE;
                int end = Math.min(start + LINES_PER_PAGE, lines.size());
                drawPage(document, font, lines.subList(start, end), pageIndex + 1, pages);
            }
            var output = new BoundedOutput();
            document.save(output);
            return output.toByteArray();
        } catch (IOException failure) {
            throw new IllegalStateException("REPORT_PDF_GENERATION_FAILED");
        }
    }

    private static List<String> lines(ReportTemplate.Preview snapshot) {
        var output = new ArrayList<String>();
        output.add("Rescore audit report");
        section(output, "Executive summary", snapshot.outline().executiveSummary());
        section(output, "Scope", snapshot.outline().scope());
        section(output, "Methodology", snapshot.outline().methodology());
        section(output, "Limitations", snapshot.outline().limitations());
        output.add("");
        output.add("Findings");
        for (var row : snapshot.rows()) {
            section(output, row.severity().name() + " | " + row.copy().title(), row.copy().summary());
            appendWrapped(output, "References: "
                    + String.join(", ", row.references().stream().map(reference -> reference.identifier()).toList()));
            if (output.size() > MAX_PAGES * LINES_PER_PAGE) throw tooLarge();
        }
        return output;
    }

    private static void section(List<String> output, String label, String text) {
        output.add("");
        appendWrapped(output, label);
        appendWrapped(output, text);
    }

    private static void appendWrapped(List<String> output, String text) {
        String normalized = text.replace("\r\n", "\n").replace('\r', '\n').replace("\t", "    ");
        for (String line : normalized.split("\n", -1)) {
            int start = 0;
            while (line.length() - start > MAX_COLUMNS) {
                int end = start + MAX_COLUMNS;
                int space = line.lastIndexOf(' ', end);
                if (space > start) {
                    output.add(line.substring(start, space));
                    start = space + 1;
                } else {
                    output.add(line.substring(start, end));
                    start = end;
                }
            }
            output.add(line.substring(start));
        }
    }

    private static void drawPage(PDDocument document, PDType1Font font, List<String> lines,
                                 int pageNumber, int pages) throws IOException {
        var page = new PDPage(PDRectangle.LETTER);
        document.addPage(page);
        try (var stream = new PDPageContentStream(document, page)) {
            stream.beginText();
            stream.setFont(font, FONT_SIZE);
            stream.setLeading(13f);
            stream.newLineAtOffset(54f, 738f);
            try {
                for (String line : lines) {
                    stream.showText(line);
                    stream.newLine();
                }
            } catch (IllegalArgumentException unsupported) {
                throw new IllegalStateException("REPORT_PDF_UNSUPPORTED_TEXT");
            } finally {
                stream.endText();
            }
            stream.beginText();
            stream.setFont(font, FONT_SIZE);
            stream.newLineAtOffset(54f, 38f);
            stream.showText("Page " + pageNumber + " of " + pages);
            stream.endText();
        }
    }

    private static IllegalStateException tooLarge() {
        return new IllegalStateException("REPORT_PDF_TOO_LARGE");
    }

    private static final class BoundedOutput extends ByteArrayOutputStream {
        @Override
        public synchronized void write(int value) {
            requireSpace(1);
            super.write(value);
        }

        @Override
        public synchronized void write(byte[] data, int offset, int length) {
            requireSpace(length);
            super.write(data, offset, length);
        }

        private void requireSpace(int length) {
            if (length > MAX_BYTES - size()) throw tooLarge();
        }
    }
}
