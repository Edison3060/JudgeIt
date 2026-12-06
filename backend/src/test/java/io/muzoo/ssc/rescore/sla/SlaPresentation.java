package io.muzoo.ssc.rescore.sla;

import io.muzoo.ssc.rescore.repository.ImportRepository.TrustedScope;
import java.time.Clock;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.util.Objects;
import java.util.UUID;
import tools.jackson.databind.json.JsonMapper;

final class SlaPresentation {
    private static final DateTimeFormatter OBSERVATION_FORMAT = new DateTimeFormatterBuilder().appendInstant(9).toFormatter();
    private static final JsonMapper JSON = JsonMapper.builder().build();

    enum ClockStatus { ON_TRACK, OVERDUE }

    record Detail(UUID findingId, String revision, String policyVersion, String timezone, String originalDueAt,
                  String dueAt, ClockStatus clockStatus, String asOf, String overrideRationale) {}

    record TargetDeadline(String schemaVersion, UUID sourceFindingId, String policyVersion,
                          String sourceEventAt, String dueAt, String timezone) {}

    private final SlaExceptionService exceptions;
    private final Clock clock;

    SlaPresentation(SlaExceptionService exceptions, Clock clock) {
        this.exceptions = Objects.requireNonNull(exceptions);
        this.clock = Objects.requireNonNull(clock);
    }

    Detail detail(TrustedScope scope, String token, UUID findingId) {
        var deadline = exceptions.read(scope, token, findingId);
        Instant observed = clock.instant();
        ClockStatus status = observed.isBefore(deadline.dueAt()) ? ClockStatus.ON_TRACK : ClockStatus.OVERDUE;
        return new Detail(findingId, Long.toString(deadline.revision()), Integer.toString(deadline.policyVersion()),
                deadline.timezone(), deadline.originalDueAt().toString(), deadline.dueAt().toString(),
                status, OBSERVATION_FORMAT.format(observed),
                deadline.latest() == null ? null : deadline.latest().rationale());
    }

    byte[] projectForOfflineExport(TrustedScope scope, String token, UUID findingId) {
        var deadline = exceptions.readForExport(scope, token, findingId);
        var fields = new TargetDeadline("rescore-sla-projection/0", findingId,
                Integer.toString(deadline.policyVersion()), wholeSecondUtc(deadline.startedAt()),
                wholeSecondUtc(deadline.dueAt()), deadline.timezone());
        return JSON.writeValueAsBytes(fields);
    }

    private static String wholeSecondUtc(Instant instant) {
        String text = instant.toString();
        if (instant.getNano() != 0 || text.length() != 20) {
            throw new IllegalArgumentException("SLA_EXPORT_UNSUPPORTED_TIMESTAMP");
        }
        return text;
    }
}
