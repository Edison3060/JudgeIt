package io.muzoo.ssc.rescore.sla;

import io.muzoo.ssc.rescore.domain.FindingPriority.Level;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

record SlaPolicy(Key key, Instant effectiveAt, EventKind startEvent, Level priority,
                 TimeBasis basis, ZoneId zone, int days, Set<LocalDate> holidays) {
    enum EventKind { FINALIZED }
    enum TimeBasis { ELAPSED, BUSINESS_DAYS }

    record Key(UUID organizationId, UUID clientId, int version) {
        Key {
            if (organizationId == null || clientId == null || version < 1) {
                throw new IllegalArgumentException("INVALID_SLA_POLICY_KEY");
            }
        }
    }

    SlaPolicy {
        if (key == null || effectiveAt == null || startEvent == null || priority == null || basis == null
                || effectiveAt.getNano() % 1000 != 0 || days < 1 || days > 366 || holidays == null
                || holidays.size() > 366 || holidays.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException("INVALID_SLA_POLICY");
        }
        if (zone == null || !ZoneId.getAvailableZoneIds().contains(zone.getId())) {
            throw new IllegalArgumentException("INVALID_SLA_TIMEZONE");
        }
        holidays = Set.copyOf(holidays);
        if (basis == TimeBasis.ELAPSED && !holidays.isEmpty()) {
            throw new IllegalArgumentException("INVALID_SLA_POLICY");
        }
    }

    static ZoneId parseZone(String name) {
        if (name == null || !ZoneId.getAvailableZoneIds().contains(name)) {
            throw new IllegalArgumentException("INVALID_SLA_TIMEZONE");
        }
        return ZoneId.of(name);
    }
}
