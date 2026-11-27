package io.muzoo.ssc.judgeit.report;

import io.muzoo.ssc.judgeit.report.ReportTemplate.Candidate;
import io.muzoo.ssc.judgeit.report.ReportTemplate.Outline;
import io.muzoo.ssc.judgeit.repository.ImportRepository.TrustedScope;

import java.util.List;
import java.util.Objects;

public final class ReportRenderService {
    private final ReportTemplate template;

    public ReportRenderService(ReportTemplate template) {
        this.template = Objects.requireNonNull(template);
    }

    public String renderPreview(TrustedScope scope, String sessionToken, Outline outline, List<Candidate> candidates) {
        return renderPreview(template.assemble(scope, sessionToken, outline, candidates));
    }

    static String renderPreview(ReportTemplate.Preview snapshot) {
        var html = new StringBuilder("""
                <!DOCTYPE html>
                <html lang="en">
                <head>
                <meta charset="utf-8"/>
                <meta http-equiv="Content-Security-Policy" content="default-src 'none'; base-uri 'none'; form-action 'none'"/>
                <title>JudgeIt report preview</title>
                </head>
                <body><main>
                <h1>JudgeIt audit report</h1>
                <p>Internal preview pending report approval</p>
                """);
        section(html, "Executive summary", snapshot.outline().executiveSummary());
        section(html, "Scope", snapshot.outline().scope());
        section(html, "Methodology", snapshot.outline().methodology());
        section(html, "Limitations", snapshot.outline().limitations());
        html.append("""
                <section><h2>Findings</h2>
                <table><caption>Finalized findings selected for preview</caption>
                <thead><tr><th scope="col">Title</th><th scope="col">Severity</th>
                <th scope="col">Summary</th><th scope="col">References</th></tr></thead>
                <tbody>
                """);
        for (var row : snapshot.rows()) {
            html.append("<tr><th scope=\"row\">");
            escape(html, row.copy().title());
            html.append("</th><td>").append(row.severity().name()).append("</td><td>");
            escape(html, row.copy().summary());
            html.append("</td><td>");
            escape(html, String.join(", ", row.references().stream().map(reference -> reference.identifier()).toList()));
            html.append("</td></tr>\n");
        }
        return html.append("</tbody></table></section></main></body></html>\n").toString();
    }

    private static void section(StringBuilder html, String label, String value) {
        html.append("<section><h2>").append(label).append("</h2><p>");
        escape(html, value);
        html.append("</p></section>\n");
    }

    private static void escape(StringBuilder html, String raw) {
        for (int i = 0; i < raw.length(); i++) {
            char character = raw.charAt(i);
            switch (character) {
                case '&' -> html.append("&amp;");
                case '<' -> html.append("&lt;");
                case '>' -> html.append("&gt;");
                case '"' -> html.append("&quot;");
                case '\'' -> html.append("&#39;");
                default -> html.append(character);
            }
        }
    }
}
