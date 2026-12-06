package io.muzoo.ssc.rescore.scoring;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.StringJoiner;

import io.muzoo.ssc.rescore.domain.CvssAssessment;
import io.muzoo.ssc.rescore.domain.CvssAssessment.Nomenclature;

public final class CvssValidator {
    public static final int MAX_VECTOR_LENGTH = 256;
    private static final String PREFIX = "CVSS:" + CvssAssessment.STANDARD_VERSION;

    private enum Metric {
        AV("N", "A", "L", "P"), AC("L", "H"), AT("N", "P"), PR("N", "L", "H"), UI("N", "P", "A"),
        VC("H", "L", "N"), VI("H", "L", "N"), VA("H", "L", "N"),
        SC("H", "L", "N"), SI("H", "L", "N"), SA("H", "L", "N"),
        E("X", "A", "P", "U"),
        CR("X", "H", "M", "L"), IR("X", "H", "M", "L"), AR("X", "H", "M", "L"),
        MAV("X", "N", "A", "L", "P"), MAC("X", "L", "H"), MAT("X", "N", "P"),
        MPR("X", "N", "L", "H"), MUI("X", "N", "P", "A"),
        MVC("X", "N", "L", "H"), MVI("X", "N", "L", "H"), MVA("X", "N", "L", "H"),
        MSC("X", "N", "L", "H"), MSI("X", "N", "L", "H", "S"), MSA("X", "N", "L", "H", "S"),
        S("X", "N", "P"), AU("X", "N", "Y"), R("X", "A", "U", "I"), V("X", "D", "C"),
        RE("X", "L", "M", "H"), U("X", "Clear", "Green", "Amber", "Red");

        private final Set<String> values;

        Metric(String... values) {
            this.values = Set.of(values);
        }
    }

    public record Vector(String text, String baseVector, Map<String, String> base,
                         Map<String, String> threat, Map<String, String> environmental,
                         Map<String, String> supplemental, Nomenclature nomenclature) {
        public Vector {
            base = Collections.unmodifiableMap(new LinkedHashMap<>(base));
            threat = Collections.unmodifiableMap(new LinkedHashMap<>(threat));
            environmental = Collections.unmodifiableMap(new LinkedHashMap<>(environmental));
            supplemental = Collections.unmodifiableMap(new LinkedHashMap<>(supplemental));
        }
    }

    public Vector parse(String vector) {
        if (vector == null || vector.length() > MAX_VECTOR_LENGTH) throw invalid();
        String[] segments = vector.split("/", -1);
        int baseCount = Metric.SA.ordinal() + 1;
        if (!PREFIX.equals(segments[0]) || segments.length <= baseCount) throw invalid();

        Map<String, String> base = new LinkedHashMap<>();
        Map<String, String> threat = new LinkedHashMap<>();
        Map<String, String> environmental = new LinkedHashMap<>();
        Map<String, String> supplemental = new LinkedHashMap<>();
        var baseVector = new StringJoiner("/").add(PREFIX);
        int lastIndex = -1;
        for (int i = 1; i < segments.length; i++) {
            String[] pair = segments[i].split(":", -1);
            if (pair.length != 2) throw invalid();
            Metric metric = metric(pair[0]);
            int index = metric.ordinal();
            String value = pair[1];
            if (index <= lastIndex || !metric.values.contains(value) || (i <= baseCount && index != i - 1)) {
                throw invalid();
            }
            lastIndex = index;
            if (index < baseCount) {
                base.put(metric.name(), value);
                baseVector.add(segments[i]);
            } else if (metric == Metric.E) {
                threat.put(metric.name(), value);
            } else if (index <= Metric.MSA.ordinal()) {
                environmental.put(metric.name(), value);
            } else {
                supplemental.put(metric.name(), value);
            }
        }
        boolean hasThreat = defined(threat);
        boolean hasEnvironment = defined(environmental);
        Nomenclature nomenclature = hasThreat ? (hasEnvironment ? Nomenclature.BTE : Nomenclature.BT)
                : (hasEnvironment ? Nomenclature.BE : Nomenclature.B);
        return new Vector(vector, baseVector.toString(), base, threat, environmental, supplemental, nomenclature);
    }

    private static boolean defined(Map<String, String> metrics) {
        return metrics.values().stream().anyMatch(value -> !"X".equals(value));
    }

    private static Metric metric(String name) {
        try {
            return Metric.valueOf(name);
        } catch (IllegalArgumentException exception) {
            throw invalid();
        }
    }

    private static IllegalArgumentException invalid() {
        return new IllegalArgumentException("INVALID_CVSS_VECTOR");
    }
}
