package io.muzoo.ssc.judgeit.domain;

import java.time.LocalDate;
import java.util.UUID;
import java.util.regex.Pattern;

public record FindingReference(Type type, String identifier, String link, LocalDate verifiedOn) {
    public enum Type {
        CVE(Pattern.compile("CVE-[0-9]{4}-[0-9]{4,24}"), "CVE Program"),
        CWE(Pattern.compile("CWE-[1-9][0-9]{0,8}"), "MITRE CWE"),
        OWASP(Pattern.compile("A(0[1-9]|10):(2021|2025)"), "OWASP Top 10");

        private final Pattern format;
        private final String source;

        Type(Pattern format, String source) {
            this.format = format;
            this.source = source;
        }

        private String canonicalLink(String identifier) {
            return switch (this) {
                case CVE -> "https://www.cve.org/CVERecord?id=" + identifier;
                case CWE -> "https://cwe.mitre.org/data/definitions/" + identifier.substring(4) + ".html";
                case OWASP -> "https://owasp.org/Top10/" + identifier.substring(4) + "/";
            };
        }
    }

    public FindingReference {
        if (type == null || identifier == null || identifier.length() > 33
                || !type.format.matcher(identifier).matches()
                || !type.canonicalLink(identifier).equals(link) || verifiedOn == null) {
            throw new IllegalArgumentException("INVALID_FINDING_REFERENCE");
        }
    }

    public String source() {
        return type.source;
    }

    public record Recorded(FindingReference reference, UUID recordedBy, long findingRevision) {}
}
