package io.muzoo.ssc.judgeit.scoring;

import java.math.BigDecimal;

import io.muzoo.ssc.judgeit.domain.CvssAssessment;
import io.muzoo.ssc.judgeit.domain.CvssAssessment.Nomenclature;
import us.springett.cvss.Cvss;

public final class CvssCalculator {
    public static final String ENGINE = "us.springett:cvss-calculator:1.5.1";
    private final CvssValidator validator = new CvssValidator();

    public CvssAssessment calculate(String vectorText) {
        var vector = validator.parse(vectorText);
        try {
            BigDecimal base = score(vector.baseVector());
            BigDecimal full = vector.nomenclature() == Nomenclature.B ? base : score(vector.text());
            return new CvssAssessment(vector.text(), vector.nomenclature(), base, full, ENGINE);
        } catch (RuntimeException failure) {
            throw new IllegalStateException("CVSS_CALCULATION_FAILED", failure);
        }
    }

    private static BigDecimal score(String vector) {
        return CvssAssessment.checkedScore(Cvss.fromVector(vector).calculateScore().getBaseScore());
    }
}
