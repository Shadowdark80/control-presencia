package software.ulpgc.attendance.schedule.architecture.model;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class CalendarAndAssignmentTest {
    private static final LocalDate JAN_1 = LocalDate.of(2026, 1, 1);
    private static final UUID EMPLOYEE = UUID.randomUUID();
    private static final UUID SCHEDULE = UUID.randomUUID();

    @Test
    void a_calendar_adds_and_removes_holidays() {
        WorkCalendar calendar = WorkCalendar.createNewWorkCalendar(UUID.randomUUID(), " Canarias ").withHoliday(new Holiday(JAN_1, " Año Nuevo "));
        assertEquals("canarias", calendar.normalizedName());
        assertEquals(Optional.of(new Holiday(JAN_1, "Año Nuevo")), calendar.isHolidayOn(JAN_1));
        assertThrows(IllegalStateException.class, () -> calendar.withHoliday(new Holiday(JAN_1, "Otro")));
        assertEquals(Set.of(), calendar.withoutHoliday(JAN_1).holidays());
        assertThrows(NoSuchElementException.class, () -> calendar.withoutHoliday(JAN_1.plusDays(1)));
        assertThrows(IllegalArgumentException.class, () -> WorkCalendar.createNewWorkCalendar(UUID.randomUUID(), ""));
        assertThrows(IllegalArgumentException.class, () -> new WorkCalendar(UUID.randomUUID(), "A",
                Set.of(new Holiday(JAN_1, "A"), new Holiday(JAN_1, "B"))));
        assertThrows(IllegalArgumentException.class, () -> new Holiday(JAN_1, " "));
    }

    @Test
    void an_assignment_covers_its_dates() {
        Assignment open = assignment(JAN_1, null);
        assertTrue(open.covers(JAN_1.plusYears(5)));
        assertFalse(open.covers(JAN_1.minusDays(1)));
        assertEquals(Optional.empty(), open.end());
        assertEquals(Optional.empty(), open.calendar());
        assertTrue(open.isDirect());
        Assignment january = assignment(JAN_1, JAN_1.plusDays(30));
        assertFalse(january.covers(JAN_1.plusDays(31)));
        assertThrows(IllegalArgumentException.class, () -> assignment(JAN_1, JAN_1.minusDays(1)));
    }

    @Test
    void assignments_of_the_same_assignee_overlap_when_they_share_a_day() {
        Assignment january = assignment(JAN_1, JAN_1.plusDays(30));
        assertTrue(january.overlaps(assignment(JAN_1.plusDays(30), null)));
        assertFalse(january.overlaps(assignment(JAN_1.plusDays(31), null)));
        assertTrue(assignment(JAN_1, null).overlaps(assignment(JAN_1.plusYears(1), null)));
        Assignment team = new Assignment(UUID.randomUUID(), AssigneeType.TEAM, EMPLOYEE, SCHEDULE, JAN_1, null, null);
        assertFalse(january.overlaps(team));
        assertFalse(team.isDirect());
    }

    @Test
    void an_assignment_can_be_shortened_but_not_extended() {
        Assignment january = assignment(JAN_1, JAN_1.plusDays(30));
        assertEquals(Optional.of(JAN_1.plusDays(9)), january.endOn(JAN_1.plusDays(9)).end());
        assertThrows(IllegalStateException.class, () -> january.endOn(JAN_1.plusDays(40)));
        assertThrows(IllegalArgumentException.class, () -> january.endOn(JAN_1.minusDays(1)));
        assertEquals(Optional.of(JAN_1.plusDays(400)), assignment(JAN_1, null).endOn(JAN_1.plusDays(400)).end());
    }

    @Test
    void an_expected_workday_knows_its_status_and_duration() {
        OfficeSchedule office = new OfficeSchedule(SCHEDULE, "Oficina", TimeSlot.of("08:00", "15:00"),
                Set.of(JAN_1.getDayOfWeek()), Duration.ZERO);
        ExpectedWorkday working = ExpectedWorkday.of(EMPLOYEE, JAN_1, office);
        assertEquals(WorkdayStatus.WORKING, working.status());
        assertEquals(Duration.ofHours(7), working.expectedDuration());
        assertEquals(WorkdayStatus.DAY_OFF, ExpectedWorkday.of(EMPLOYEE, JAN_1.plusDays(1), office).status());
        ExpectedWorkday holiday = ExpectedWorkday.holiday(EMPLOYEE, office, new Holiday(JAN_1, "Año Nuevo"));
        assertEquals(Optional.of("Año Nuevo"), holiday.holidayName());
        assertEquals(Duration.ZERO, holiday.expectedDuration());
        ExpectedWorkday none = ExpectedWorkday.withoutSchedule(EMPLOYEE, JAN_1);
        assertEquals(Optional.empty(), none.assignedSchedule());
        assertThrows(IllegalArgumentException.class,
                () -> new ExpectedWorkday(EMPLOYEE, JAN_1, WorkdayStatus.WORKING, office, List.of(), null));
        assertThrows(IllegalArgumentException.class,
                () -> new ExpectedWorkday(EMPLOYEE, JAN_1, WorkdayStatus.DAY_OFF, null, List.of(), null));
    }

    private static Assignment assignment(LocalDate from, LocalDate to) {
        return new Assignment(UUID.randomUUID(), AssigneeType.EMPLOYEE, EMPLOYEE, SCHEDULE, from, to, null);
    }
}
