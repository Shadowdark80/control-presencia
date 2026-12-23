package software.ulpgc.attendance.schedule.architecture.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.schedule.architecture.model.AssigneeType;
import software.ulpgc.attendance.schedule.architecture.model.Assignment;
import software.ulpgc.attendance.schedule.architecture.model.EmployeeStatus;
import software.ulpgc.attendance.schedule.architecture.model.ExpectedWorkday;
import software.ulpgc.attendance.schedule.architecture.model.OnCallSchedule;
import software.ulpgc.attendance.schedule.architecture.model.WorkdayStatus;
import software.ulpgc.attendance.schedule.infrastructure.adapters.persistence.InMemoryAssignmentRepository;
import software.ulpgc.attendance.schedule.infrastructure.adapters.persistence.InMemoryCalendarRepository;
import software.ulpgc.attendance.schedule.infrastructure.adapters.persistence.InMemoryScheduleRepository;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class AssignmentAndWorkdayUseCaseTest {
    private static final LocalDate MONDAY = LocalDate.of(2026, 1, 5);
    private static final UUID ANA = UUID.randomUUID();
    private static final UUID LUIS = UUID.randomUUID();
    private static final UUID RETIRED = UUID.randomUUID();
    private static final UUID OFFICE_TEAM = UUID.randomUUID();
    private static final UUID OTHER_TEAM = UUID.randomUUID();

    private final FakeEmployeeDirectory directory = new FakeEmployeeDirectory()
            .withEmployee(ANA, EmployeeStatus.ACTIVE)
            .withEmployee(LUIS, EmployeeStatus.ACTIVE)
            .withEmployee(RETIRED, EmployeeStatus.INACTIVE)
            .withTeam(OFFICE_TEAM, ANA, LUIS)
            .withTeam(OTHER_TEAM, LUIS);
    private final InMemoryAssignmentRepository repository = new InMemoryAssignmentRepository();
    private final ScheduleUseCase schedules = new ScheduleUseCase(new InMemoryScheduleRepository(), UUID::randomUUID);
    private final CalendarUseCase calendars = new CalendarUseCase(new InMemoryCalendarRepository(), UUID::randomUUID);
    private final AssignmentUseCase assignments = new AssignmentUseCase(repository, schedules, calendars, directory, UUID::randomUUID);
    private final WorkdayUseCase workdays = new WorkdayUseCase(repository, schedules, calendars, directory);
    private String office;
    private String onCall;
    private String calendar;

    @BeforeEach
    void setUp() {
        office = schedules.create(ScheduleAndCalendarUseCaseTest.office("Oficina")).id().toString();
        onCall = schedules.create(id -> new OnCallSchedule(id, "Guardias", MONDAY, LocalTime.of(8, 0), Duration.ofHours(24),
                2, Duration.ZERO)).id().toString();
        calendar = calendars.create("Canarias").id().toString();
        calendars.addHoliday(calendar, MONDAY.plusDays(1), "Fiesta local");
    }

    @Test
    void assigns_a_schedule_to_a_team_or_an_employee() {
        Assignment team = assignments.assign(AssigneeType.TEAM, OFFICE_TEAM.toString(), office, MONDAY, null, calendar);
        Assignment direct = assignments.assign(AssigneeType.EMPLOYEE, ANA.toString(), onCall, MONDAY, MONDAY.plusDays(9), null);
        assertEquals(team, assignments.get(team.id().toString()));
        assertEquals(Set.of(team, direct), Set.copyOf(assignments.list()));
        assertEquals(List.of(direct), assignments.listFor(ANA.toString()));
        assertEquals(Optional.of(MONDAY.plusDays(2)), assignments.end(direct.id().toString(), MONDAY.plusDays(2)).end());
        assertEquals(Optional.of(MONDAY.plusDays(2)), assignments.get(direct.id().toString()).end());
    }

    @Test
    void rejects_invalid_assignments() {
        String ana = ANA.toString();
        assertThrows(NoSuchElementException.class, () -> assignments.assign(AssigneeType.TEAM, UUID.randomUUID().toString(), office, MONDAY, null, null));
        assertThrows(NoSuchElementException.class, () -> assignments.assign(AssigneeType.EMPLOYEE, UUID.randomUUID().toString(), office, MONDAY, null, null));
        assertThrows(IllegalStateException.class, () -> assignments.assign(AssigneeType.EMPLOYEE, RETIRED.toString(), office, MONDAY, null, null));
        assertThrows(NoSuchElementException.class, () -> assignments.assign(AssigneeType.EMPLOYEE, ana, UUID.randomUUID().toString(), MONDAY, null, null));
        assertThrows(NoSuchElementException.class, () -> assignments.assign(AssigneeType.EMPLOYEE, ana, office, MONDAY, null, UUID.randomUUID().toString()));
        assertThrows(NullPointerException.class, () -> assignments.assign(null, ana, office, MONDAY, null, null));
        assertThrows(IllegalArgumentException.class, () -> assignments.assign(AssigneeType.EMPLOYEE, ana, office, MONDAY, MONDAY.minusDays(1), null));
        assignments.assign(AssigneeType.EMPLOYEE, ana, office, MONDAY, null, null);
        assertThrows(IllegalStateException.class, () -> assignments.assign(AssigneeType.EMPLOYEE, ana, onCall, MONDAY.plusYears(1), null, null));
        assertThrows(NoSuchElementException.class, () -> assignments.get(UUID.randomUUID().toString()));
    }

    @Test
    void the_team_schedule_applies_with_its_holidays() {
        assignments.assign(AssigneeType.TEAM, OFFICE_TEAM.toString(), office, MONDAY, null, calendar);
        List<ExpectedWorkday> week = workdays.expectedWorkdays(ANA.toString(), MONDAY, MONDAY.plusDays(6));
        assertEquals(List.of(WorkdayStatus.WORKING, WorkdayStatus.HOLIDAY, WorkdayStatus.WORKING, WorkdayStatus.WORKING,
                WorkdayStatus.WORKING, WorkdayStatus.DAY_OFF, WorkdayStatus.DAY_OFF), week.stream().map(ExpectedWorkday::status).toList());
        assertEquals(Optional.of("Fiesta local"), week.get(1).holidayName());
        assertEquals(Duration.ofHours(7), week.getFirst().expectedDuration());
    }

    @Test
    void a_direct_assignment_wins_over_the_team_one() {
        assignments.assign(AssigneeType.TEAM, OFFICE_TEAM.toString(), office, MONDAY, null, calendar);
        assignments.assign(AssigneeType.EMPLOYEE, ANA.toString(), onCall, MONDAY.plusDays(2), MONDAY.plusDays(3), null);
        List<ExpectedWorkday> days = workdays.expectedWorkdays(ANA.toString(), MONDAY.plusDays(2), MONDAY.plusDays(4));
        assertEquals(List.of("Guardias", "Guardias", "Oficina"),
                days.stream().map(day -> day.assignedSchedule().orElseThrow().name()).toList());
        assertEquals(List.of(WorkdayStatus.WORKING, WorkdayStatus.DAY_OFF, WorkdayStatus.WORKING),
                days.stream().map(ExpectedWorkday::status).toList());
    }

    @Test
    void days_without_an_assignment_have_no_schedule() {
        assignments.assign(AssigneeType.EMPLOYEE, ANA.toString(), office, MONDAY, null, null);
        assertEquals(WorkdayStatus.NO_SCHEDULE, workdays.expectedWorkdays(ANA.toString(), MONDAY.minusDays(1), MONDAY).getFirst().status());
        assertThrows(NoSuchElementException.class, () -> workdays.expectedWorkdays(ANA.toString(), MONDAY.minusDays(3), MONDAY.minusDays(1)));
    }

    @Test
    void rejects_invalid_queries() {
        assignments.assign(AssigneeType.TEAM, OFFICE_TEAM.toString(), office, MONDAY, null, null);
        assignments.assign(AssigneeType.TEAM, OTHER_TEAM.toString(), onCall, MONDAY, null, null);
        assertThrows(IllegalStateException.class, () -> workdays.expectedWorkdays(LUIS.toString(), MONDAY, MONDAY));
        assertThrows(NoSuchElementException.class, () -> workdays.expectedWorkdays(UUID.randomUUID().toString(), MONDAY, MONDAY));
        assertThrows(IllegalArgumentException.class, () -> workdays.expectedWorkdays(ANA.toString(), MONDAY, MONDAY.minusDays(1)));
        assertThrows(IllegalArgumentException.class, () -> workdays.expectedWorkdays(ANA.toString(), MONDAY, MONDAY.plusDays(366)));
        assertEquals(366, workdays.expectedWorkdays(ANA.toString(), MONDAY, MONDAY.plusDays(365)).size());
        assertThrows(NullPointerException.class, () -> workdays.expectedWorkdays(null, MONDAY, MONDAY));
    }
}
