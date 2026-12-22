package software.ulpgc.attendance.schedule.architecture.model;

import java.time.DayOfWeek;
import java.time.Duration;
import java.util.EnumSet;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public final class ScheduleRules {
    public static final Duration MAX_TOLERANCE = Duration.ofHours(2);
    private static final int MAX_NAME_LENGTH = 60;

    private ScheduleRules() {
    }

    public static String normalize(String name) {
        return name.strip().toLowerCase(Locale.ROOT);
    }

    static void requireId(UUID id) {
        Objects.requireNonNull(id, "Schedule id is required.");
    }

    static String requireName(String name) {
        Objects.requireNonNull(name, "name is required.");
        String trimmed = name.strip();
        if (trimmed.isEmpty() || trimmed.length() > MAX_NAME_LENGTH)
            throw new IllegalArgumentException("Schedule name must have between 1 and " + MAX_NAME_LENGTH + " characters.");
        return trimmed;
    }

    static void requireTolerance(Duration tolerance) {
        Objects.requireNonNull(tolerance, "tolerance is required.");
        if (tolerance.isNegative() || tolerance.compareTo(MAX_TOLERANCE) > 0)
            throw new IllegalArgumentException("Tolerance must be between 0 and " + MAX_TOLERANCE.toMinutes() + " minutes.");
    }

    static Set<DayOfWeek> requireWorkDays(Set<DayOfWeek> workDays) {
        Objects.requireNonNull(workDays, "workDays are required.");
        if (workDays.isEmpty()) throw new IllegalArgumentException("A schedule needs at least one working day.");
        return Set.copyOf(EnumSet.copyOf(workDays));
    }
}
