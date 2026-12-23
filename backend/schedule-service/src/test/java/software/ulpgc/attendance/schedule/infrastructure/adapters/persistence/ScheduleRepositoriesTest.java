package software.ulpgc.attendance.schedule.infrastructure.adapters.persistence;

import com.google.gson.Gson;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.schedule.architecture.model.AssigneeType;
import software.ulpgc.attendance.schedule.architecture.model.Assignment;
import software.ulpgc.attendance.schedule.architecture.model.Holiday;
import software.ulpgc.attendance.schedule.architecture.model.OnCallSchedule;
import software.ulpgc.attendance.schedule.architecture.model.RotatingSchedule;
import software.ulpgc.attendance.schedule.architecture.model.RotationDay;
import software.ulpgc.attendance.schedule.architecture.model.Schedule;
import software.ulpgc.attendance.schedule.architecture.model.ScheduleType;
import software.ulpgc.attendance.schedule.architecture.model.SplitSchedule;
import software.ulpgc.attendance.schedule.architecture.model.TimeSlot;
import software.ulpgc.attendance.schedule.architecture.model.WorkCalendar;
import software.ulpgc.attendance.schedule.architecture.ports.out.AssignmentRepositoryPort;
import software.ulpgc.attendance.schedule.architecture.ports.out.CalendarRepositoryPort;
import software.ulpgc.attendance.schedule.architecture.ports.out.ScheduleRepositoryPort;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ScheduleRepositoriesTest {
    private static final LocalDate JAN_1 = LocalDate.of(2026, 1, 1);
    private static final int DEMO_SCHEDULES = 4;
    private static final int DEMO_ASSIGNMENTS = 4;
    private static final UUID NURSING = UUID.fromString("00000000-0000-0000-0003-000000000003");
    private static final UUID CANARIAS = UUID.fromString("00000000-0000-0000-0004-000000000001");
    private final Database database = new Database("jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=PostgreSQL;DB_CLOSE_DELAY=-1", "sa", "");
    private final Gson gson = new Gson();

    @Test
    void in_memory_repositories_save_and_find() {
        assertSchedulesSaveAndFind(new InMemoryScheduleRepository(), 0);
        assertCalendarsSaveAndFind(new InMemoryCalendarRepository(), 0);
        assertAssignmentsSaveAndFind(new InMemoryScheduleRepository(), new InMemoryCalendarRepository(), new InMemoryAssignmentRepository(), 0);
    }

    @Test
    void jdbc_repositories_save_and_find() {
        assertSchedulesSaveAndFind(new JdbcScheduleRepository(database, gson), DEMO_SCHEDULES);
        assertCalendarsSaveAndFind(new JdbcCalendarRepository(database), 1);
        assertAssignmentsSaveAndFind(new JdbcScheduleRepository(database, gson), new JdbcCalendarRepository(database),
                new JdbcAssignmentRepository(database), DEMO_ASSIGNMENTS);
    }

    @Test
    void jdbc_repositories_load_the_fictitious_demo_data_once() {
        new JdbcScheduleRepository(database, gson);
        JdbcScheduleRepository schedules = new JdbcScheduleRepository(database, gson);
        assertEquals(List.of(ScheduleType.ROTATING, ScheduleType.ON_CALL, ScheduleType.OFFICE, ScheduleType.SPLIT),
                schedules.findAll().stream().map(Schedule::type).toList());
        RotatingSchedule nursing = (RotatingSchedule) schedules.findById(NURSING).orElseThrow();
        assertEquals(8, nursing.cycle().size());
        assertEquals("Noche", nursing.shiftsOn(LocalDate.of(2026, 1, 9)).getFirst().label());
        assertEquals(10, new JdbcCalendarRepository(database).findById(CANARIAS).orElseThrow().holidays().size());
        assertEquals(DEMO_ASSIGNMENTS, new JdbcAssignmentRepository(database).findAll().size());
    }

    private void assertSchedulesSaveAndFind(ScheduleRepositoryPort repository, int demo) {
        Schedule split = new SplitSchedule(UUID.randomUUID(), "Tienda", TimeSlot.of("09:00", "13:00"), TimeSlot.of("17:00", "20:00"),
                Set.of(DayOfWeek.MONDAY, DayOfWeek.SATURDAY), Duration.ofMinutes(5));
        Schedule rotating = new RotatingSchedule(UUID.randomUUID(), "Rotativo", JAN_1,
                List.of(RotationDay.shift("Noche", TimeSlot.of("22:00", "06:00")), RotationDay.dayOff()), Duration.ZERO);
        Schedule onCall = new OnCallSchedule(UUID.randomUUID(), "Guardia 12 h", JAN_1, LocalTime.of(20, 0), Duration.ofHours(12), 3,
                Duration.ofMinutes(10));
        List.of(split, rotating, onCall).forEach(repository::save);
        assertEquals(Optional.of(split), repository.findById(split.id()));
        assertEquals(Optional.of(rotating), repository.findByName(" ROTATIVO "));
        assertEquals(Optional.of(onCall), repository.findById(onCall.id()));
        assertEquals(Optional.empty(), repository.findById(UUID.randomUUID()));
        assertEquals(demo + 3, repository.findAll().size());
    }

    private void assertCalendarsSaveAndFind(CalendarRepositoryPort repository, int demo) {
        WorkCalendar calendar = WorkCalendar.createNewWorkCalendar(UUID.randomUUID(), "Madrid").withHoliday(new Holiday(JAN_1, "Año Nuevo"));
        repository.save(calendar);
        WorkCalendar updated = calendar.withHoliday(new Holiday(JAN_1.plusDays(5), "Reyes")).withoutHoliday(JAN_1);
        repository.save(updated);
        assertEquals(Optional.of(updated), repository.findById(calendar.id()));
        assertEquals(Optional.of(updated), repository.findByName("madrid"));
        assertEquals(demo + 1, repository.findAll().size());
    }

    private void assertAssignmentsSaveAndFind(ScheduleRepositoryPort schedules, CalendarRepositoryPort calendars,
                                              AssignmentRepositoryPort repository, int demo) {
        Schedule schedule = new OnCallSchedule(UUID.randomUUID(), "Guardia corta", JAN_1, LocalTime.NOON, Duration.ofHours(2), 1, Duration.ZERO);
        WorkCalendar calendar = WorkCalendar.createNewWorkCalendar(UUID.randomUUID(), "Calendario de prueba");
        schedules.save(schedule);
        calendars.save(calendar);
        UUID employee = UUID.randomUUID();
        Assignment assignment = new Assignment(UUID.randomUUID(), AssigneeType.EMPLOYEE, employee, schedule.id(), JAN_1, null, calendar.id());
        repository.save(assignment);
        Assignment ended = assignment.endOn(JAN_1.plusDays(9));
        repository.save(ended);
        assertEquals(Optional.of(ended), repository.findById(assignment.id()));
        assertEquals(List.of(ended), repository.findByAssignee(employee));
        assertEquals(Optional.empty(), repository.findById(UUID.randomUUID()));
        assertEquals(demo + 1, repository.findAll().size());
    }
}
