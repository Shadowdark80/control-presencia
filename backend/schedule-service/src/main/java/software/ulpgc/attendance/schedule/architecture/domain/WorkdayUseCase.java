package software.ulpgc.attendance.schedule.architecture.domain;

import software.ulpgc.attendance.schedule.architecture.model.Assignment;
import software.ulpgc.attendance.schedule.architecture.model.EmployeeStatus;
import software.ulpgc.attendance.schedule.architecture.model.ExpectedWorkday;
import software.ulpgc.attendance.schedule.architecture.model.Schedule;
import software.ulpgc.attendance.schedule.architecture.model.WorkdayStatus;
import software.ulpgc.attendance.schedule.architecture.ports.in.CalendarService;
import software.ulpgc.attendance.schedule.architecture.ports.in.ScheduleService;
import software.ulpgc.attendance.schedule.architecture.ports.in.WorkdayService;
import software.ulpgc.attendance.schedule.architecture.ports.out.AssignmentRepositoryPort;
import software.ulpgc.attendance.schedule.architecture.ports.out.EmployeeDirectoryPort;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

public class WorkdayUseCase implements WorkdayService {
    public static final int MAX_DAYS = 366;

    private final AssignmentRepositoryPort assignments;
    private final ScheduleService schedules;
    private final CalendarService calendars;
    private final EmployeeDirectoryPort directory;

    public WorkdayUseCase(AssignmentRepositoryPort assignments, ScheduleService schedules, CalendarService calendars,
                          EmployeeDirectoryPort directory) {
        this.assignments = assignments;
        this.schedules = schedules;
        this.calendars = calendars;
        this.directory = directory;
    }

    @Override
    public List<ExpectedWorkday> expectedWorkdays(String employeeId, LocalDate from, LocalDate to) {
        UUID employee = Ids.parse(employeeId, "employeeId");
        requireValidRange(from, to);
        if (directory.statusOf(employee) == EmployeeStatus.NOT_FOUND)
            throw new NoSuchElementException("Employee " + employeeId + " does not exist.");
        List<Assignment> candidates = assignmentsOf(employee);
        List<ExpectedWorkday> workdays = from.datesUntil(to.plusDays(1))
                .map(date -> expectedOn(employee, date, candidates))
                .toList();
        if (workdays.stream().allMatch(day -> day.status() == WorkdayStatus.NO_SCHEDULE))
            throw new NoSuchElementException("Employee " + employeeId + " has no schedule assigned between " + from + " and " + to + ".");
        return workdays;
    }

    private List<Assignment> assignmentsOf(UUID employee) {
        return Stream.concat(Stream.of(employee), directory.teamsOf(employee).stream())
                .flatMap(assignee -> assignments.findByAssignee(assignee).stream())
                .toList();
    }

    private ExpectedWorkday expectedOn(UUID employee, LocalDate date, List<Assignment> candidates) {
        return assignmentOn(date, candidates)
                .map(assignment -> expectedWith(employee, date, assignment))
                .orElseGet(() -> ExpectedWorkday.withoutSchedule(employee, date));
    }

    private Optional<Assignment> assignmentOn(LocalDate date, List<Assignment> candidates) {
        List<Assignment> covering = candidates.stream().filter(assignment -> assignment.covers(date)).toList();
        Optional<Assignment> direct = covering.stream().filter(Assignment::isDirect).findFirst();
        if (direct.isPresent()) return direct;
        if (covering.size() > 1)
            throw new IllegalStateException("The employee belongs to several teams with a schedule on " + date
                    + "; assign a schedule to the employee directly.");
        return covering.stream().findFirst();
    }

    private ExpectedWorkday expectedWith(UUID employee, LocalDate date, Assignment assignment) {
        Schedule schedule = schedules.get(assignment.scheduleId().toString());
        return assignment.calendar()
                .flatMap(calendar -> calendars.get(calendar.toString()).isHolidayOn(date))
                .map(holiday -> ExpectedWorkday.holiday(employee, schedule, holiday))
                .orElseGet(() -> ExpectedWorkday.of(employee, date, schedule));
    }

    private static void requireValidRange(LocalDate from, LocalDate to) {
        Objects.requireNonNull(from, "from is required.");
        Objects.requireNonNull(to, "to is required.");
        if (to.isBefore(from)) throw new IllegalArgumentException("'to' (" + to + ") is before 'from' (" + from + ").");
        if (ChronoUnit.DAYS.between(from, to) >= MAX_DAYS)
            throw new IllegalArgumentException("A query can cover at most " + MAX_DAYS + " days.");
    }
}
