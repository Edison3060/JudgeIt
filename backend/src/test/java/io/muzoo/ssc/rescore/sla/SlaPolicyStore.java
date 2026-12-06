package io.muzoo.ssc.rescore.sla;

import io.muzoo.ssc.rescore.domain.FindingPriority.Level;
import java.sql.Date;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.jdbc.core.JdbcTemplate;

final class SlaPolicyStore {
    private final JdbcTemplate jdbc;
    private final String table;

    SlaPolicyStore(JdbcTemplate jdbc, String schema) {
        if (!schema.matches("rescore_ci_[a-f0-9]{32}")) {
            throw new IllegalArgumentException("INVALID_SLA_FIXTURE_SCHEMA");
        }
        this.jdbc = jdbc;
        this.table = schema + ".ci_sla_policy_versions";
    }

    void insert(SlaPolicy policy) {
        var key = policy.key();
        String holidays = policy.holidays().stream().sorted().map(LocalDate::toString)
                .collect(Collectors.joining(","));
        int inserted = jdbc.update("""
                INSERT INTO %s (organization_id, client_id, version, effective_at, start_event,
                    priority, time_basis, timezone, days, holidays)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, string_to_array(?, ',')::date[])
                ON CONFLICT (organization_id, client_id, version) DO NOTHING
                """.formatted(table), key.organizationId(), key.clientId(), key.version(),
                policy.effectiveAt().atOffset(ZoneOffset.UTC), policy.startEvent().name(), policy.priority().name(),
                policy.basis().name(), policy.zone().getId(), policy.days(), holidays);
        if (inserted == 0) {
            throw new IllegalArgumentException("DUPLICATE_SLA_POLICY_VERSION");
        }
    }

    SlaPolicy require(SlaPolicy.Key key) {
        return jdbc.query("""
                SELECT effective_at, start_event, priority, time_basis, timezone, days, holidays
                FROM %s WHERE organization_id = ? AND client_id = ? AND version = ?
                """.formatted(table), (row, index) -> {
                    var dates = row.getArray("holidays");
                    Set<LocalDate> holidays;
                    try {
                        holidays = Arrays.stream((Date[]) dates.getArray()).map(Date::toLocalDate)
                                .collect(Collectors.toUnmodifiableSet());
                    } finally {
                        dates.free();
                    }
                    return new SlaPolicy(key, row.getObject("effective_at", OffsetDateTime.class).toInstant(),
                            SlaPolicy.EventKind.valueOf(row.getString("start_event")),
                            Level.valueOf(row.getString("priority")),
                            SlaPolicy.TimeBasis.valueOf(row.getString("time_basis")),
                            SlaPolicy.parseZone(row.getString("timezone")), row.getInt("days"), holidays);
                }, key.organizationId(), key.clientId(), key.version()).stream().findFirst()
                .orElseThrow(() -> new IllegalArgumentException("UNKNOWN_SLA_POLICY_VERSION"));
    }
}
