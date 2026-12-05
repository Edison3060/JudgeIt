package io.muzoo.ssc.judgeit.scoring;

import java.math.BigDecimal;

import io.muzoo.ssc.judgeit.domain.CvssAssessment.Nomenclature;
import io.muzoo.ssc.judgeit.domain.CvssAssessment.Severity;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CvssCalculatorTest {
    private final CvssCalculator calculator = new CvssCalculator();

    @Test
    void matchesPublishedScoresAcrossAllNomenclatures() {
        String base = CvssValidationTest.BASE;
        verify(base, "10.0", "10.0", Nomenclature.B, Severity.CRITICAL);
        verify(CvssValidationTest.ENRICHED, "10.0", "8.9", Nomenclature.BTE, Severity.HIGH);

        String threat = "CVSS:4.0/AV:N/AC:L/AT:P/PR:N/UI:P/VC:H/VI:H/VA:H/SC:N/SI:N/SA:N/E:U";
        verify(threat, "7.7", "5.2", Nomenclature.BT, Severity.MEDIUM);

        String safety = "CVSS:4.0/AV:A/AC:L/AT:N/PR:N/UI:N/VC:H/VI:H/VA:N/SC:N/SI:N/SA:N";
        verify(safety + "/S:P", "8.6", "8.6", Nomenclature.B, Severity.HIGH);
        verify(safety + "/MSI:S/S:P", "8.6", "9.7", Nomenclature.BE, Severity.CRITICAL);
    }

    @Test
    void preservesExplicitUndefinedAndHandlesZeroImpact() {
        String zero = "CVSS:4.0/AV:N/AC:L/AT:N/PR:N/UI:N/VC:N/VI:N/VA:N/SC:N/SI:N/SA:N";
        verify(zero + "/E:X/CR:X/U:Red", "0.0", "0.0", Nomenclature.B, Severity.NONE);
        String mitigated = "CVSS:4.0/AV:L/AC:L/AT:N/PR:L/UI:N/VC:H/VI:H/VA:H/SC:N/SI:N/SA:N"
                + "/E:A/MVC:N/MVI:N/MVA:N";
        verify(mitigated, "8.5", "0.0", Nomenclature.BTE, Severity.NONE);
    }

    private void verify(String vector, String base, String score, Nomenclature nomenclature, Severity severity) {
        var result = calculator.calculate(vector);
        assertEquals(vector, result.vector());
        assertEquals(new BigDecimal(base), result.baseScore());
        assertEquals(new BigDecimal(score), result.score());
        assertEquals(nomenclature, result.nomenclature());
        assertEquals(severity, result.severity());
        assertEquals("us.springett:cvss-calculator:1.5.1", result.engine());
    }
}
