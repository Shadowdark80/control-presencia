package software.ulpgc.attendance.schedule.architecture.model;

import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class SchedulesTest {
    private static final UUID ID = UUID.randomUUID();
    private static final Duration FIVE_MINUTES = Duration.ofMinutes(5);
    private static final Set<DayOfWeek> WEEKDAYS = Set.of(DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
            DayOfWeek.THURSDAY, DayOfWeek.FRIDAY);
    private static final LocalDate MONDAY = LocalDate.of(2026, 1, 5);

    @Test
    void a_time_slot_can_cross_midnight() {
        TimeSlot night = TimeSlot.of("22:00", "06:00");
        assertTrue(night.crossesMidnight());
        assertEquals(Duration.ofHours(8), night.duration());
        assertEquals(new Shift("Night", MONDAY.atTime(22, 0), MONDAY.plusDays(1).atTime(6, 0)), night.on(MONDAY, "Night"));
        assertEquals("22:00-06:00", night.toString());
        assertFalse(TimeSlot.of("08:00", "15:00").crossesMidnight());
        assertThrows(IllegalArgumentException.class, () -> TimeSlot.of("08:00", "08:00"));
        assertThrows(NullPointerException.class, () -> new TimeSlot(null, LocalTime.NOON));
    }

    @Test
    void a_shift_must_end_after_it_starts() {
        LocalDateTime start = MONDAY.atTime(8, 0);
        assertThrows(IllegalArgumentException.class, () -> new Shift("Bad", start, start));
        assertEquals(Duration.ofHours(1), new Shift("Ok", start, start.plusHours(1)).duration());
    }

    @Test
    void an_office_schedule_works_one_slot_on_its_work_days() {
        OfficeSchedule office = new OfficeSchedule(ID, "  Oficina  ", TimeSlot.of("08:00", "15:00"), WEEKDAYS, FIVE_MINUTES);
        assertEquals("Oficina", office.name());
        assertEquals(ScheduleType.OFFICE, office.type());
        assertEquals(List.of(new Shift("Workday", MONDAY.atTime(8, 0), MONDAY.atTime(15, 0))), office.shiftsOn(MONDAY));
        assertEquals(List.of(), office.shiftsOn(MONDAY.minusDays(1)));
    }

    @Test
    void every_schedule_validates_its_common_rules() {
        TimeSlot slot = TimeSlot.of("08:00", "15:00");
        assertThrows(NullPointerException.class, () -> new OfficeSchedule(null, "A", slot, WEEKDAYS, FIVE_MINUTES));
        assertThrows(IllegalArgumentException.class, () -> new OfficeSchedule(ID, " ", slot, WEEKDAYS, FIVE_MINUTES));
        assertThrows(IllegalArgumentException.class, () -> new OfficeSchedule(ID, "x".repeat(61), slot, WEEKDAYS, FIVE_MINUTES));
        assertThrows(IllegalArgumentException.class, () -> new OfficeSchedule(ID, "A", slot, Set.of(), FIVE_MINUTES));
        assertThrows(IllegalArgumentException.class, () -> new OfficeSchedule(ID, "A", slot, WEEKDAYS, Duration.ofMinutes(-1)));
        assertThrows(IllegalArgumentException.class, () -> new OfficeSchedule(ID, "A", slot, WEEKDAYS, Duration.ofMinutes(121)));
        assertThrows(NullPointerException.class, () -> new OfficeSchedule(ID, "A", null, WEEKDAYS, FIVE_MINUTES));
        assertEquals("oficina", ScheduleRules.normalize(" OFICINA "));
    }

    @Test
    void a_split_schedule_has_two_slots_and_a_break() {
        SplitSchedule split = new SplitSchedule(ID, "Restaurante", TimeSlot.of("12:00", "16:00"), TimeSlot.of("19:30", "23:30"),
                Set.of(DayOfWeek.MONDAY), FIVE_MINUTES);
        assertEquals(ScheduleType.SPLIT, split.type());
        assertEquals(Duration.ofMinutes(210), split.breakLength());
        assertEquals(List.of("First slot", "Second slot"), split.shiftsOn(MONDAY).stream().map(Shift::label).toList());
        assertEquals(List.of(), split.shiftsOn(MONDAY.plusDays(1)));
        assertThrows(IllegalArgumentException.class, () -> new SplitSchedule(ID, "A", TimeSlot.of("12:00", "16:00"),
                TimeSlot.of("15:00", "20:00"), WEEKDAYS, FIVE_MINUTES));
        assertThrows(IllegalArgumentException.class, () -> new SplitSchedule(ID, "A", TimeSlot.of("22:00", "02:00"),
                TimeSlot.of("10:00", "12:00"), WEEKDAYS, FIVE_MINUTES));
    }

    @Test
    void a_rotating_schedule_repeats_its_cycle_from_its_start() {
        RotatingSchedule rotating = new RotatingSchedule(ID, "Enfermería", MONDAY, List.of(
                RotationDay.shift("Morning", TimeSlot.of("07:00", "15:00")),
                RotationDay.shift("Night", TimeSlot.of("23:00", "07:00")),
                RotationDay.dayOff()), FIVE_MINUTES);
        assertEquals(ScheduleType.ROTATING, rotating.type());
        assertEquals(List.of(), rotating.shiftsOn(MONDAY.minusDays(1)));
        assertEquals("Morning", rotating.shiftsOn(MONDAY).getFirst().label());
        assertEquals(MONDAY.plusDays(2).atTime(7, 0), rotating.shiftsOn(MONDAY.plusDays(1)).getFirst().end());
        assertEquals(List.of(), rotating.shiftsOn(MONDAY.plusDays(2)));
        assertEquals("Morning", rotating.shiftsOn(MONDAY.plusDays(30)).getFirst().label());
        assertThrows(IllegalArgumentException.class,
                () -> new RotatingSchedule(ID, "A", MONDAY, List.of(RotationDay.dayOff()), FIVE_MINUTES));
        assertThrows(IllegalArgumentException.class, () -> new RotationDay(" ", null));
        assertThrows(NullPointerException.class, () -> RotationDay.shift("Morning", null));
    }

    @Test
    void an_on_call_schedule_has_a_duty_every_few_days() {
        OnCallSchedule onCall = new OnCallSchedule(ID, "Guardias", MONDAY, LocalTime.of(8, 0), Duration.ofHours(24), 4, FIVE_MINUTES);
        assertEquals(ScheduleType.ON_CALL, onCall.type());
        assertEquals(List.of(new Shift("On-call duty", MONDAY.atTime(8, 0), MONDAY.plusDays(1).atTime(8, 0))), onCall.shiftsOn(MONDAY));
        assertEquals(List.of(), onCall.shiftsOn(MONDAY.plusDays(1)));
        assertEquals(1, onCall.shiftsOn(MONDAY.plusDays(8)).size());
        assertEquals(List.of(), onCall.shiftsOn(MONDAY.minusDays(4)));
        LocalTime eight = LocalTime.of(8, 0);
        assertThrows(IllegalArgumentException.class, () -> new OnCallSchedule(ID, "A", MONDAY, eight, Duration.ZERO, 4, FIVE_MINUTES));
        assertThrows(IllegalArgumentException.class, () -> new OnCallSchedule(ID, "A", MONDAY, eight, Duration.ofHours(49), 4, FIVE_MINUTES));
        assertThrows(IllegalArgumentException.class, () -> new OnCallSchedule(ID, "A", MONDAY, eight, Duration.ofHours(8), 0, FIVE_MINUTES));
        assertThrows(IllegalArgumentException.class, () -> new OnCallSchedule(ID, "A", MONDAY, eight, Duration.ofHours(30), 1, FIVE_MINUTES));
    }
}
