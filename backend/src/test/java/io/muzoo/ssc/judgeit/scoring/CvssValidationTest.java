package io.muzoo.ssc.judgeit.scoring;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import io.muzoo.ssc.judgeit.domain.CvssAssessment;
import io.muzoo.ssc.judgeit.domain.CvssAssessment.Nomenclature;
import io.muzoo.ssc.judgeit.domain.CvssAssessment.Severity;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CvssValidationTest {
    static final String BASE = "CVSS:4.0/AV:N/AC:L/AT:N/PR:N/UI:N/VC:H/VI:H/VA:H/SC:H/SI:H/SA:H";
    static final String ENRICHED = BASE + "/E:A/CR:H/IR:H/AR:H/MAV:L/MAT:P";
    private final CvssValidator validator = new CvssValidator();

    @Test
    void preservesPublishedBaseThreatAndEnvironmentalMetrics() {
        var vector = validator.parse(ENRICHED);
        assertEquals(ENRICHED, vector.text());
        assertEquals(BASE, vector.baseVector());
        assertEquals(11, vector.base().size());
        assertEquals("N", vector.base().get("AV"));
        assertEquals(Map.of("E", "A"), vector.threat());
        assertEquals(Map.of("CR", "H", "IR", "H", "AR", "H", "MAV", "L", "MAT", "P"), vector.environmental());
        assertTrue(vector.supplemental().isEmpty());
        assertEquals("CVSS-BTE", vector.nomenclature().label());
        assertThrows(UnsupportedOperationException.class, () -> vector.base().put("AV", "L"));
    }

    @Test
    void distinguishesUndefinedFromDefinedAndPreservesSupplementalMetrics() {
        var base = validator.parse(BASE + "/E:X/CR:X/S:P/U:Red");
        assertEquals(Nomenclature.B, base.nomenclature());
        assertEquals("X", base.threat().get("E"));
        assertEquals(Map.of("S", "P", "U", "Red"), base.supplemental());
        assertEquals(Nomenclature.BT, validator.parse(BASE + "/E:U/CR:X").nomenclature());
        assertEquals(Nomenclature.BE, validator.parse(BASE + "/E:X/MSI:S").nomenclature());
    }

    @Test
    void mapsExactScoresToFirstSeverityBands() {
        var scores = List.of("0.0", "0.1", "3.9", "4.0", "6.9", "7.0", "8.9", "9.0", "10.0");
        var expected = List.of(Severity.NONE, Severity.LOW, Severity.LOW, Severity.MEDIUM, Severity.MEDIUM,
                Severity.HIGH, Severity.HIGH, Severity.CRITICAL, Severity.CRITICAL);
        for (int i = 0; i < scores.size(); i++) {
            var score = new BigDecimal(scores.get(i));
            assertEquals(expected.get(i), new CvssAssessment(BASE, Nomenclature.B, score, score, "fixture").severity());
        }
    }

    @Test
    void rejectsWrongStandardInvalidValuesAndMalformedVectorsWithStableErrors() {
        Stream.of(null, "", BASE.replace("4.0", "3.1"), BASE.replace("/AT:N", ""),
                BASE.replace("AV:N/AC:L", "AC:L/AV:N"), BASE.replace("/AV:N", "/AV:Network"),
                BASE.replace("/VC:H", "/C:H"), BASE + "/E:A/E:P", BASE + "/CR:H/E:A",
                BASE + "/MSC:S", BASE + "/U:red", BASE + "/", BASE + "//E:A",
                BASE + "/E:A:U", BASE + "/E:A\n", BASE + "/ZZ:X", "X".repeat(257)).forEach(input ->
                assertEquals("INVALID_CVSS_VECTOR",
                        assertThrows(IllegalArgumentException.class, () -> validator.parse(input)).getMessage()));
    }

    @Test
    void rejectsNonfiniteOverpreciseAndOutOfRangeScores() {
        for (double score : new double[]{Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY,
                -0.1, 10.1, 5.15}) {
            assertEquals("INVALID_CVSS_SCORE",
                    assertThrows(IllegalArgumentException.class, () -> CvssAssessment.checkedScore(score)).getMessage());
        }
        assertEquals("INCONSISTENT_CVSS_SCORE", assertThrows(IllegalArgumentException.class, () ->
                new CvssAssessment(BASE, Nomenclature.B, BigDecimal.ZERO, BigDecimal.ONE, "fixture")).getMessage());
    }
}
