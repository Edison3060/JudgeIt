package io.muzoo.ssc.rescore.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record CvssAssessment(String vector, Nomenclature nomenclature, BigDecimal baseScore,
                             BigDecimal score, String engine) {
    public static final String STANDARD_VERSION = "4.0";

    public CvssAssessment {
        Objects.requireNonNull(vector);
        Objects.requireNonNull(nomenclature);
        Objects.requireNonNull(engine);
        baseScore = checkedScore(baseScore);
        score = checkedScore(score);
        if (nomenclature == Nomenclature.B && baseScore.compareTo(score) != 0) {
            throw new IllegalArgumentException("INCONSISTENT_CVSS_SCORE");
        }
    }

    public record Recorded(CvssAssessment assessment, long findingRevision, UUID scoredBy, Instant recordedAt) {}

    public enum Nomenclature {
        B, BT, BE, BTE;

        public String label() {
            return "CVSS-" + name();
        }
    }

    public enum Severity {
        NONE, LOW, MEDIUM, HIGH, CRITICAL
    }

    public Severity severity() {
        if (score.signum() == 0) return Severity.NONE;
        if (score.compareTo(BigDecimal.valueOf(4)) < 0) return Severity.LOW;
        if (score.compareTo(BigDecimal.valueOf(7)) < 0) return Severity.MEDIUM;
        if (score.compareTo(BigDecimal.valueOf(9)) < 0) return Severity.HIGH;
        return Severity.CRITICAL;
    }

    public static BigDecimal checkedScore(double value) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("INVALID_CVSS_SCORE");
        }
        return checkedScore(BigDecimal.valueOf(value));
    }

    private static BigDecimal checkedScore(BigDecimal value) {
        if (value == null || value.signum() < 0 || value.compareTo(BigDecimal.TEN) > 0
                || value.stripTrailingZeros().scale() > 1) {
            throw new IllegalArgumentException("INVALID_CVSS_SCORE");
        }
        return value.setScale(1, RoundingMode.UNNECESSARY);
    }
}
