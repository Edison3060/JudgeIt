package io.muzoo.ssc.judgeit.sla;

import io.muzoo.ssc.judgeit.domain.FindingPriority.Level;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SlaDeadlineTest {
    private static final Instant EFFECTIVE = Instant.parse("2026-01-01T00:00:00Z");
    private static final Instant NOW = Instant.parse("2026-12-01T00:00:00Z");
    private static final UUID FINDING = UUID.fromString("5f6a07fd-5417-4908-b26a-fcec0799d42a");
    private static final SlaPolicy.Key KEY = new SlaPolicy.Key(UUID.randomUUID(), UUID.randomUUID(), 7);
    private final SlaService service = new SlaService(Clock.fixed(NOW, ZoneOffset.UTC));

    @Test
    void businessDeadlinePreservesWallTimeAcrossWeekendAndSpringOffsetChange() {
        var policy = policy(SlaPolicy.TimeBasis.BUSINESS_DAYS, "America/New_York", 1, Set.of());
        var start = event("2026-03-06T14:00:00Z");
        var result = service.calculate(policy, start, Level.HIGH, Duration.ZERO);
        assertEquals(new SlaService.Deadline(FINDING, KEY, SlaPolicy.TimeBasis.BUSINESS_DAYS,
                "America/New_York", start.at(), Instant.parse("2026-03-09T13:00:00Z")), result);
    }

    @Test
    void elapsedDaysRemainTwentyFourHoursDuringAutumnOffsetChange() {
        var policy = policy(SlaPolicy.TimeBasis.ELAPSED, "America/New_York", 2, Set.of());
        var result = service.calculate(policy, event("2026-10-31T13:00:00Z"), Level.HIGH, Duration.ZERO);
        assertEquals(Instant.parse("2026-11-02T13:00:00Z"), result.dueAt());
    }

    @Test
    void businessDaysSkipExplicitHolidaysInPolicyTimezone() {
        var policy = policy(SlaPolicy.TimeBasis.BUSINESS_DAYS, "Asia/Bangkok", 1,
                Set.of(LocalDate.parse("2026-11-23")));
        var result = service.calculate(policy, event("2026-11-20T02:00:00Z"), Level.HIGH, Duration.ZERO);
        assertEquals(Instant.parse("2026-11-24T02:00:00Z"), result.dueAt());
    }

    @Test
    void futureOrBackdatedEventsAndUnmappedPriorityFailWithoutChangingCalculation() {
        var policy = policy(SlaPolicy.TimeBasis.ELAPSED, "Asia/Bangkok", 2, Set.of());
        var valid = event("2026-11-20T02:00:00Z");
        assertRejection("INVALID_SLA_START_EVENT", () -> service.calculate(policy,
                event("2025-12-31T23:59:59Z"), Level.HIGH, Duration.ZERO));
        assertRejection("INVALID_SLA_START_EVENT", () -> service.calculate(policy,
                event("2026-12-01T00:00:01Z"), Level.HIGH, Duration.ZERO));
        assertRejection("SLA_PRIORITY_NOT_MAPPED", () -> service.calculate(policy, valid, Level.LOW, Duration.ZERO));
        assertEquals(Instant.parse("2026-11-22T02:00:00Z"),
                service.calculate(policy, valid, Level.HIGH, Duration.ZERO).dueAt());
    }

    @Test
    void pausesAndOverflowFailPredictably() {
        var policy = policy(SlaPolicy.TimeBasis.ELAPSED, "Asia/Bangkok", 2, Set.of());
        var start = event("2026-11-20T02:00:00Z");
        assertRejection("INVALID_SLA_PAUSE", () -> service.calculate(policy, start, Level.HIGH, Duration.ofSeconds(-1)));
        assertRejection("INVALID_SLA_PAUSE", () -> service.calculate(policy, start, Level.HIGH, Duration.ofSeconds(1)));
        assertRejection("INVALID_SLA_PAUSE", () -> service.calculate(policy, start, Level.HIGH, null));
        var upperLimit = new SlaService(Clock.fixed(Instant.MAX, ZoneOffset.UTC));
        assertRejection("SLA_DEADLINE_OUT_OF_RANGE", () -> upperLimit.calculate(policy,
                new SlaService.StartEvent(FINDING, SlaPolicy.EventKind.FINALIZED, Instant.MAX.minusSeconds(60)),
                Level.HIGH, Duration.ZERO));
        assertEquals(Instant.parse("2026-11-22T02:00:00Z"),
                service.calculate(policy, start, Level.HIGH, Duration.ZERO).dueAt());
    }

    private static SlaPolicy policy(SlaPolicy.TimeBasis basis, String zone, int days, Set<LocalDate> holidays) {
        return new SlaPolicy(KEY, EFFECTIVE, SlaPolicy.EventKind.FINALIZED, Level.HIGH, basis,
                SlaPolicy.parseZone(zone), days, holidays);
    }

    private static SlaService.StartEvent event(String at) {
        return new SlaService.StartEvent(FINDING, SlaPolicy.EventKind.FINALIZED, Instant.parse(at));
    }

    private static void assertRejection(String code, Runnable action) {
        assertEquals(code, assertThrows(IllegalArgumentException.class, action::run).getMessage());
    }
}
