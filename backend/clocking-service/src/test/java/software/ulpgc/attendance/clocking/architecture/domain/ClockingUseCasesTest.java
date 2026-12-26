package software.ulpgc.attendance.clocking.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.clocking.architecture.model.Clocking;
import software.ulpgc.attendance.clocking.architecture.model.ClockingOrigin;
import software.ulpgc.attendance.clocking.architecture.model.ClockingType;
import software.ulpgc.attendance.clocking.architecture.model.EmployeeStatus;
import software.ulpgc.attendance.clocking.architecture.model.Presence;
import software.ulpgc.attendance.clocking.infrastructure.adapters.persistence.InMemoryClockingRepository;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ClockingUseCasesTest {
    private static final ZoneId MADRID = ZoneId.of("Europe/Madrid");
    private static final LocalDate MONDAY = LocalDate.of(2026, 1, 5);
    private static final UUID ANA = UUID.randomUUID();
    private static final UUID LUIS = UUID.randomUUID();
    private static final UUID RETIRED = UUID.randomUUID();

    private final TestClock clock = new TestClock(Instant.parse("2026-01-05T07:00:00Z"), MADRID);
    private final FakeEmployeeDirectory directory = new FakeEmployeeDirectory()
            .withEmployee(ANA, EmployeeStatus.ACTIVE).withEmployee(LUIS, EmployeeStatus.ACTIVE).withEmployee(RETIRED, EmployeeStatus.INACTIVE);
    private final InMemoryClockingRepository repository = new InMemoryClockingRepository();
    private final ClockingUseCase clockings = new ClockingUseCase(repository, directory, UUID::randomUUID, clock);
    private final PresenceUseCase presences = new PresenceUseCase(repository, directory);

    @Test
    void clocks_in_and_out_with_the_local_time_of_the_workplace() {
        Clocking in = clockings.clock(ANA.toString(), ClockingType.IN, ClockingOrigin.CLOCKING_TERMINAL, null, null);
        assertEquals(LocalDateTime.of(2026, 1, 5, 8, 0), in.occurredAt());
        assertEquals(Instant.parse("2026-01-05T07:00:00Z"), in.recordedAt());
        assertTrue(presences.presenceOf(ANA.toString()).isPresent());
        clock.advance(Duration.ofHours(7));
        Clocking out = clockings.clock(ANA.toString(), ClockingType.OUT, ClockingOrigin.WEB, null, null);
        assertEquals(in, clockings.get(in.id().toString()));
        assertEquals(List.of(in, out), clockings.listFor(ANA.toString(), MONDAY, MONDAY));
        assertFalse(presences.presenceOf(ANA.toString()).isPresent());
    }

    @Test
    void a_manual_clocking_fixes_a_forgotten_clock_out() {
        clockings.clock(ANA.toString(), ClockingType.IN, ClockingOrigin.CLOCKING_TERMINAL, null, null);
        clock.advance(Duration.ofDays(1));
        LocalDateTime threePm = MONDAY.atTime(15, 0, 30);
        Clocking fix = clockings.clock(ANA.toString(), ClockingType.OUT, ClockingOrigin.MANUAL, threePm, "Forgot to clock out");
        assertEquals(threePm, fix.occurredAt());
        assertEquals("Forgot to clock out", fix.note());
    }

    @Test
    void rejects_invalid_clockings() {
        String ana = ANA.toString();
        assertThrows(NoSuchElementException.class, () -> clockings.clock(UUID.randomUUID().toString(), ClockingType.IN, ClockingOrigin.WEB, null, null));
        assertThrows(IllegalStateException.class, () -> clockings.clock(RETIRED.toString(), ClockingType.IN, ClockingOrigin.WEB, null, null));
        assertThrows(IllegalStateException.class, () -> clockings.clock(ana, ClockingType.OUT, ClockingOrigin.WEB, null, null));
        assertThrows(IllegalArgumentException.class, () -> clockings.clock(ana, ClockingType.IN, ClockingOrigin.WEB, MONDAY.atTime(7, 0), null));
        assertThrows(IllegalArgumentException.class, () -> clockings.clock(ana, ClockingType.IN, ClockingOrigin.WEB, null, "Note"));
        assertThrows(NullPointerException.class, () -> clockings.clock(ana, ClockingType.IN, ClockingOrigin.MANUAL, null, "Note"));
        assertThrows(IllegalArgumentException.class, () -> clockings.clock(ana, ClockingType.IN, ClockingOrigin.MANUAL, MONDAY.atTime(9, 0), "Future"));
        assertThrows(IllegalArgumentException.class, () -> clockings.clock(ana, ClockingType.IN, ClockingOrigin.MANUAL, MONDAY.atTime(7, 0), " "));
        assertThrows(NullPointerException.class, () -> clockings.clock(ana, ClockingType.IN, null, null, null));
        assertThrows(IllegalArgumentException.class, () -> clockings.clock("not-a-uuid", ClockingType.IN, ClockingOrigin.WEB, null, null));
        clockings.clock(ana, ClockingType.IN, ClockingOrigin.WEB, null, null);
        assertThrows(IllegalStateException.class, () -> clockings.clock(ana, ClockingType.IN, ClockingOrigin.WEB, null, null));
        assertEquals(1, repository.findBetween(MONDAY.atStartOfDay(), MONDAY.plusDays(1).atStartOfDay()).size());
    }

    @Test
    void lists_clockings_by_employee_or_for_everybody() {
        clockings.clock(ANA.toString(), ClockingType.IN, ClockingOrigin.WEB, null, null);
        clock.advance(Duration.ofDays(1));
        clockings.clock(LUIS.toString(), ClockingType.IN, ClockingOrigin.WEB, null, null);
        assertEquals(1, clockings.listFor(ANA.toString(), MONDAY, MONDAY.plusDays(1)).size());
        assertEquals(List.of(), clockings.listFor(ANA.toString(), MONDAY.plusDays(1), MONDAY.plusDays(1)));
        assertEquals(2, clockings.listBetween(MONDAY, MONDAY.plusDays(1)).size());
        assertThrows(NoSuchElementException.class, () -> clockings.listFor(UUID.randomUUID().toString(), MONDAY, MONDAY));
        assertThrows(IllegalArgumentException.class, () -> clockings.listBetween(MONDAY, MONDAY.minusDays(1)));
        assertThrows(IllegalArgumentException.class, () -> clockings.listBetween(MONDAY, MONDAY.plusDays(366)));
        assertThrows(NullPointerException.class, () -> clockings.listBetween(null, MONDAY));
        assertThrows(NoSuchElementException.class, () -> clockings.get(UUID.randomUUID().toString()));
    }

    @Test
    void lists_who_is_present_now() {
        clockings.clock(LUIS.toString(), ClockingType.IN, ClockingOrigin.WEB, null, null);
        clock.advance(Duration.ofMinutes(5));
        clockings.clock(ANA.toString(), ClockingType.IN, ClockingOrigin.WEB, null, null);
        clock.advance(Duration.ofMinutes(5));
        assertEquals(List.of(LUIS, ANA), presences.present().stream().map(Presence::employeeId).toList());
        clockings.clock(LUIS.toString(), ClockingType.OUT, ClockingOrigin.WEB, null, null);
        assertEquals(List.of(ANA), presences.present().stream().map(Presence::employeeId).toList());
        assertThrows(NoSuchElementException.class, () -> presences.presenceOf(UUID.randomUUID().toString()));
        assertFalse(presences.presenceOf(RETIRED.toString()).isPresent());
    }
}
