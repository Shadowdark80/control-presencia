package software.ulpgc.attendance.schedule.architecture.model;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public record SplitSchedule(UUID id, String name, TimeSlot firstSlot, TimeSlot secondSlot, Set<DayOfWeek> workDays,
                            Duration tolerance) implements Schedule {

    public SplitSchedule {
        ScheduleRules.requireId(id);
        name = ScheduleRules.requireName(name);
        Objects.requireNonNull(firstSlot, "firstSlot is required.");
        Objects.requireNonNull(secondSlot, "secondSlot is required.");
        if (firstSlot.crossesMidnight())
            throw new IllegalArgumentException("The first slot of a split schedule cannot cross midnight.");
        if (!secondSlot.start().isAfter(firstSlot.end()))
            throw new IllegalArgumentException("The second slot (" + secondSlot + ") must start after the first one ends ("
                    + firstSlot + ").");
        workDays = ScheduleRules.requireWorkDays(workDays);
        ScheduleRules.requireTolerance(tolerance);
    }

    @Override
    public ScheduleType type() {
        return ScheduleType.SPLIT;
    }

    @Override
    public List<Shift> shiftsOn(LocalDate date) {
        if (!workDays.contains(date.getDayOfWeek())) return List.of();
        return List.of(firstSlot.on(date, "First slot"), secondSlot.on(date, "Second slot"));
    }

    public Duration breakLength() {
        return Duration.between(firstSlot.end(), secondSlot.start());
    }
}
