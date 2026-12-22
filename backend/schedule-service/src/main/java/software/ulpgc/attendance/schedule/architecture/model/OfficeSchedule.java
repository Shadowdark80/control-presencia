package software.ulpgc.attendance.schedule.architecture.model;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public record OfficeSchedule(UUID id, String name, TimeSlot slot, Set<DayOfWeek> workDays, Duration tolerance)
        implements Schedule {

    public OfficeSchedule {
        ScheduleRules.requireId(id);
        name = ScheduleRules.requireName(name);
        Objects.requireNonNull(slot, "slot is required.");
        workDays = ScheduleRules.requireWorkDays(workDays);
        ScheduleRules.requireTolerance(tolerance);
    }

    @Override
    public ScheduleType type() {
        return ScheduleType.OFFICE;
    }

    @Override
    public List<Shift> shiftsOn(LocalDate date) {
        return workDays.contains(date.getDayOfWeek()) ? List.of(slot.on(date, "Workday")) : List.of();
    }
}
