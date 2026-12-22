package software.ulpgc.attendance.schedule.architecture.model;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public record OnCallSchedule(UUID id, String name, LocalDate firstDuty, LocalTime startTime, Duration length,
                             int everyDays, Duration tolerance) implements Schedule {
    public static final Duration MAX_LENGTH = Duration.ofHours(48);

    public OnCallSchedule {
        ScheduleRules.requireId(id);
        name = ScheduleRules.requireName(name);
        Objects.requireNonNull(firstDuty, "firstDuty is required.");
        Objects.requireNonNull(startTime, "startTime is required.");
        Objects.requireNonNull(length, "length is required.");
        if (length.isNegative() || length.isZero() || length.compareTo(MAX_LENGTH) > 0)
            throw new IllegalArgumentException("A duty must last between 1 minute and " + MAX_LENGTH.toHours() + " hours.");
        if (everyDays < 1) throw new IllegalArgumentException("Duties must repeat every 1 day or more.");
        if (length.compareTo(Duration.ofDays(everyDays)) > 0)
            throw new IllegalArgumentException("A duty cannot last longer than the time between two duties.");
        ScheduleRules.requireTolerance(tolerance);
    }

    @Override
    public ScheduleType type() {
        return ScheduleType.ON_CALL;
    }

    @Override
    public List<Shift> shiftsOn(LocalDate date) {
        if (!isDutyDay(date)) return List.of();
        return List.of(new Shift("On-call duty", date.atTime(startTime), date.atTime(startTime).plus(length)));
    }

    private boolean isDutyDay(LocalDate date) {
        long daysSinceFirst = ChronoUnit.DAYS.between(firstDuty, date);
        return daysSinceFirst >= 0 && daysSinceFirst % everyDays == 0;
    }
}
