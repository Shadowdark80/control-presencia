package software.ulpgc.attendance.schedule.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.schedule.architecture.model.OfficeSchedule;
import software.ulpgc.attendance.schedule.architecture.model.Schedule;
import software.ulpgc.attendance.schedule.architecture.model.TimeSlot;
import software.ulpgc.attendance.schedule.architecture.model.WorkCalendar;
import software.ulpgc.attendance.schedule.infrastructure.adapters.persistence.InMemoryCalendarRepository;
import software.ulpgc.attendance.schedule.infrastructure.adapters.persistence.InMemoryScheduleRepository;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.*;

class ScheduleAndCalendarUseCaseTest {
    private static final LocalDate JAN_6 = LocalDate.of(2026, 1, 6);
    private final ScheduleUseCase schedules = new ScheduleUseCase(new InMemoryScheduleRepository(), UUID::randomUUID);
    private final CalendarUseCase calendars = new CalendarUseCase(new InMemoryCalendarRepository(), UUID::randomUUID);

    @Test
    void creates_gets_and_lists_schedules_with_unique_names() {
        Schedule office = schedules.create(office("Oficina"));
        assertEquals(office, schedules.get(office.id().toString()));
        assertEquals(List.of(office), schedules.list());
        assertThrows(IllegalStateException.class, () -> schedules.create(office(" OFICINA ")));
        assertThrows(NoSuchElementException.class, () -> schedules.get(UUID.randomUUID().toString()));
        assertThrows(IllegalArgumentException.class, () -> schedules.get("not-a-uuid"));
        assertThrows(NullPointerException.class, () -> schedules.create(null));
    }

    @Test
    void manages_calendars_and_their_holidays() {
        WorkCalendar calendar = calendars.create("Canarias 2026");
        String id = calendar.id().toString();
        assertEquals("Reyes", calendars.addHoliday(id, JAN_6, "Reyes").isHolidayOn(JAN_6).orElseThrow().description());
        assertEquals(1, calendars.get(id).holidays().size());
        assertThrows(IllegalStateException.class, () -> calendars.addHoliday(id, JAN_6, "Otro"));
        assertEquals(Set.of(), calendars.removeHoliday(id, JAN_6).holidays());
        assertEquals(List.of(calendars.get(id)), calendars.list());
        assertThrows(IllegalStateException.class, () -> calendars.create("canarias 2026"));
        assertThrows(NoSuchElementException.class, () -> calendars.get(UUID.randomUUID().toString()));
    }

    static Function<UUID, Schedule> office(String name) {
        return id -> new OfficeSchedule(id, name, TimeSlot.of("08:00", "15:00"),
                Set.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY),
                Duration.ofMinutes(5));
    }
}
