package software.ulpgc.attendance.schedule.architecture.model;

import java.time.Duration;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public record RotatingSchedule(UUID id, String name, LocalDate cycleStart, List<RotationDay> cycle, Duration tolerance)
        implements Schedule {

    public RotatingSchedule {
        ScheduleRules.requireId(id);
        name = ScheduleRules.requireName(name);
        Objects.requireNonNull(cycleStart, "cycleStart is required.");
        cycle = List.copyOf(Objects.requireNonNull(cycle, "cycle is required."));
        if (cycle.stream().allMatch(RotationDay::isDayOff))
            throw new IllegalArgumentException("A rotation cycle needs at least one working day.");
        ScheduleRules.requireTolerance(tolerance);
    }

    @Override
    public ScheduleType type() {
        return ScheduleType.ROTATING;
    }

    @Override
    public List<Shift> shiftsOn(LocalDate date) {
        if (date.isBefore(cycleStart)) return List.of();
        RotationDay day = dayOfCycle(date);
        return day.workingSlot().map(slot -> List.of(slot.on(date, day.label()))).orElseGet(List::of);
    }

    private RotationDay dayOfCycle(LocalDate date) {
        long daysSinceStart = ChronoUnit.DAYS.between(cycleStart, date);
        return cycle.get((int) (daysSinceStart % cycle.size()));
    }
}
