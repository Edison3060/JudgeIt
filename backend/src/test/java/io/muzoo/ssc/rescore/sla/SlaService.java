package io.muzoo.ssc.rescore.sla;

import io.muzoo.ssc.rescore.domain.FindingPriority.Level;
import java.time.Clock;
import java.time.DateTimeException;
import java.time.DayOfWeek;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.Objects;
import java.util.UUID;

final class SlaService {
    record StartEvent(UUID findingId, SlaPolicy.EventKind kind, Instant at) {}

    record Deadline(UUID findingId, SlaPolicy.Key policyKey, SlaPolicy.TimeBasis basis,
                    String timezone, Instant startedAt, Instant dueAt) {}

    private final Clock clock;

    SlaService(Clock clock) {
        this.clock = Objects.requireNonNull(clock);
    }

    Deadline calculate(SlaPolicy policy, StartEvent event, Level priority, Duration pause) {
        if (event == null || event.findingId() == null || event.at() == null || event.kind() != policy.startEvent()
                || event.at().isBefore(policy.effectiveAt()) || event.at().isAfter(clock.instant())) {
            throw new IllegalArgumentException("INVALID_SLA_START_EVENT");
        }
        if (priority != policy.priority()) {
            throw new IllegalArgumentException("SLA_PRIORITY_NOT_MAPPED");
        }
        if (!Duration.ZERO.equals(pause)) {
            throw new IllegalArgumentException("INVALID_SLA_PAUSE");
        }
        try {
            Instant due = switch (policy.basis()) {
                case ELAPSED -> event.at().plus(Duration.ofDays(policy.days()));
                case BUSINESS_DAYS -> businessDeadline(policy, event.at());
            };
            return new Deadline(event.findingId(), policy.key(), policy.basis(), policy.zone().getId(), event.at(), due);
        } catch (DateTimeException | ArithmeticException invalid) {
            throw new IllegalArgumentException("SLA_DEADLINE_OUT_OF_RANGE");
        }
    }

    private static Instant businessDeadline(SlaPolicy policy, Instant start) {
        ZonedDateTime localStart = start.atZone(policy.zone());
        LocalDate date = localStart.toLocalDate();
        for (int remaining = policy.days(); remaining > 0;) {
            date = date.plusDays(1);
            if (date.getDayOfWeek() != DayOfWeek.SATURDAY && date.getDayOfWeek() != DayOfWeek.SUNDAY
                    && !policy.holidays().contains(date)) {
                if (!date.equals(date.atTime(localStart.toLocalTime()).atZone(policy.zone()).toLocalDate())) {
                    throw new DateTimeException("Business deadline crosses a skipped local date");
                }
                remaining--;
            }
        }
        return date.atTime(localStart.toLocalTime()).atZone(policy.zone()).toInstant();
    }
}
