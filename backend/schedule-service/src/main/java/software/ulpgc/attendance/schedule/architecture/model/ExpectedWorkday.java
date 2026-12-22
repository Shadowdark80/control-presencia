package software.ulpgc.attendance.schedule.architecture.model;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public record ExpectedWorkday(UUID employeeId, LocalDate date, WorkdayStatus status, Schedule schedule,
                              List<Shift> shifts, String holiday) {

    public ExpectedWorkday {
        Objects.requireNonNull(employeeId, "Employee id is required.");
        Objects.requireNonNull(date, "date is required.");
        Objects.requireNonNull(status, "status is required.");
        shifts = List.copyOf(Objects.requireNonNull(shifts, "shifts are required."));
        if ((status == WorkdayStatus.NO_SCHEDULE) != (schedule == null))
            throw new IllegalArgumentException("Only a day without schedule has no schedule.");
        if ((status == WorkdayStatus.WORKING) == shifts.isEmpty())
            throw new IllegalArgumentException("Only a working day has shifts.");
    }

    public static ExpectedWorkday of(UUID employeeId, LocalDate date, Schedule schedule) {
        List<Shift> shifts = schedule.shiftsOn(date);
        WorkdayStatus status = shifts.isEmpty() ? WorkdayStatus.DAY_OFF : WorkdayStatus.WORKING;
        return new ExpectedWorkday(employeeId, date, status, schedule, shifts, null);
    }

    public static ExpectedWorkday holiday(UUID employeeId, Schedule schedule, Holiday holiday) {
        return new ExpectedWorkday(employeeId, holiday.date(), WorkdayStatus.HOLIDAY, schedule, List.of(), holiday.description());
    }

    public static ExpectedWorkday withoutSchedule(UUID employeeId, LocalDate date) {
        return new ExpectedWorkday(employeeId, date, WorkdayStatus.NO_SCHEDULE, null, List.of(), null);
    }

    public Optional<Schedule> assignedSchedule() {
        return Optional.ofNullable(schedule);
    }

    public Optional<String> holidayName() {
        return Optional.ofNullable(holiday);
    }

    public Duration expectedDuration() {
        return shifts.stream().map(Shift::duration).reduce(Duration.ZERO, Duration::plus);
    }
}
