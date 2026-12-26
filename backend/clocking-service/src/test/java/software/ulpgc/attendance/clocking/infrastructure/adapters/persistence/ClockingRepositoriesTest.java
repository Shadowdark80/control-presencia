package software.ulpgc.attendance.clocking.infrastructure.adapters.persistence;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.clocking.architecture.model.Clocking;
import software.ulpgc.attendance.clocking.architecture.model.ClockingOrigin;
import software.ulpgc.attendance.clocking.architecture.model.ClockingType;
import software.ulpgc.attendance.clocking.architecture.ports.out.ClockingRepositoryPort;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class ClockingRepositoriesTest {
    private static final int DEMO_CLOCKINGS = 21;
    private static final LocalDate DAY = LocalDate.of(2026, 3, 2);
    private static final UUID EMP_004 = UUID.fromString("00000000-0000-0000-0001-000000000004");
    private final Database database = new Database("jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=PostgreSQL;DB_CLOSE_DELAY=-1", "sa", "");

    @Test
    void in_memory_repository_saves_and_finds() {
        assertSavesAndFinds(new InMemoryClockingRepository(), 0);
    }

    @Test
    void jdbc_repository_saves_and_finds() {
        assertSavesAndFinds(new JdbcClockingRepository(database), DEMO_CLOCKINGS);
    }

    @Test
    void jdbc_repository_loads_the_fictitious_demo_data_once() {
        new JdbcClockingRepository(database);
        JdbcClockingRepository repository = new JdbcClockingRepository(database);
        assertEquals(DEMO_CLOCKINGS, repository.findBetween(LocalDate.of(2026, 1, 1).atStartOfDay(), LocalDate.of(2026, 2, 1).atStartOfDay()).size());
        Clocking manual = repository.findById(UUID.fromString("00000000-0000-0000-0006-000000000010")).orElseThrow();
        assertEquals(ClockingOrigin.MANUAL, manual.origin());
        assertEquals(Instant.parse("2026-01-09T09:00:00Z"), manual.recordedAt());
        assertEquals(List.of(EMP_004), repository.findLastOfEachEmployee().stream().filter(Clocking::isEntry).map(Clocking::employeeId).toList());
    }

    @Test
    void in_memory_repository_never_replaces_a_clocking() {
        InMemoryClockingRepository repository = new InMemoryClockingRepository();
        Clocking clocking = clocking(UUID.randomUUID(), ClockingType.IN, DAY.atTime(8, 0));
        repository.save(clocking);
        assertThrows(IllegalStateException.class, () -> repository.save(clocking));
    }

    private void assertSavesAndFinds(ClockingRepositoryPort repository, int demo) {
        UUID ana = UUID.randomUUID();
        UUID luis = UUID.randomUUID();
        Clocking anaIn = clocking(ana, ClockingType.IN, DAY.atTime(8, 0));
        Clocking anaOut = new Clocking(UUID.randomUUID(), ana, ClockingType.OUT, DAY.atTime(15, 0), ClockingOrigin.MANUAL, "Fix", Instant.parse("2026-03-03T09:00:00Z"));
        Clocking luisIn = clocking(luis, ClockingType.IN, DAY.plusDays(1).atTime(7, 0));
        List.of(anaOut, luisIn, anaIn).forEach(repository::save);
        assertEquals(Optional.of(anaOut), repository.findById(anaOut.id()));
        assertEquals(Optional.of(anaOut), repository.findLast(ana));
        assertEquals(Optional.empty(), repository.findLast(UUID.randomUUID()));
        assertEquals(List.of(anaIn, anaOut), repository.findByEmployee(ana, DAY.atStartOfDay(), DAY.plusDays(1).atStartOfDay()));
        assertEquals(List.of(anaIn, anaOut, luisIn), repository.findBetween(DAY.atStartOfDay(), DAY.plusDays(2).atStartOfDay()));
        assertEquals(List.of(anaIn), repository.findBetween(DAY.atStartOfDay(), DAY.atTime(15, 0)));
        List<Clocking> last = repository.findLastOfEachEmployee();
        assertEquals(demo == 0 ? 2 : 8, last.size());
        assertTrue(last.containsAll(List.of(anaOut, luisIn)));
    }

    private static Clocking clocking(UUID employee, ClockingType type, LocalDateTime at) {
        return new Clocking(UUID.randomUUID(), employee, type, at, ClockingOrigin.CLOCKING_TERMINAL, null, Instant.parse("2026-03-02T08:00:00Z"));
    }
}
