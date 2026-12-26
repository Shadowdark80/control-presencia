package software.ulpgc.attendance.clocking.architecture.domain;

import software.ulpgc.attendance.clocking.architecture.model.Clocking;
import software.ulpgc.attendance.clocking.architecture.model.ClockingOrigin;
import software.ulpgc.attendance.clocking.architecture.model.ClockingType;
import software.ulpgc.attendance.clocking.architecture.model.Presence;
import software.ulpgc.attendance.clocking.architecture.ports.in.ClockingService;
import software.ulpgc.attendance.clocking.architecture.ports.out.ClockingRepositoryPort;
import software.ulpgc.attendance.clocking.architecture.ports.out.EmployeeDirectoryPort;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Supplier;

public class ClockingUseCase implements ClockingService {
    public static final int MAX_DAYS = 366;

    private final ClockingRepositoryPort repository;
    private final KnownEmployees employees;
    private final Supplier<UUID> idGenerator;
    private final Clock clock;

    public ClockingUseCase(ClockingRepositoryPort repository, EmployeeDirectoryPort directory, Supplier<UUID> idGenerator,
                           Clock clock) {
        this.repository = repository;
        this.employees = new KnownEmployees(directory);
        this.idGenerator = idGenerator;
        this.clock = clock;
    }

    @Override
    public synchronized Clocking clock(String employeeId, ClockingType type, ClockingOrigin origin, LocalDateTime at,
                                       String note) {
        UUID employee = Ids.parse(employeeId, "employeeId");
        Objects.requireNonNull(origin, "origin is required.");
        Clocking clocking = new Clocking(idGenerator.get(), employee, type, occurredAt(origin, at), origin,
                origin.setsItsOwnTime() ? note : requireNoNote(note), clock.instant());
        employees.requireActive(employee);
        Presence.of(employee, repository.findLast(employee)).requireAccepts(clocking);
        repository.save(clocking);
        return clocking;
    }

    @Override
    public Clocking get(String clockingId) {
        UUID id = Ids.parse(clockingId, "Clocking id");
        return repository.findById(id).orElseThrow(() -> new NoSuchElementException("Clocking " + clockingId + " does not exist."));
    }

    @Override
    public List<Clocking> listFor(String employeeId, LocalDate from, LocalDate to) {
        UUID employee = Ids.parse(employeeId, "employeeId");
        requireValidRange(from, to);
        employees.requireExisting(employee);
        return repository.findByEmployee(employee, from.atStartOfDay(), to.plusDays(1).atStartOfDay());
    }

    @Override
    public List<Clocking> listBetween(LocalDate from, LocalDate to) {
        requireValidRange(from, to);
        return repository.findBetween(from.atStartOfDay(), to.plusDays(1).atStartOfDay());
    }

    private LocalDateTime occurredAt(ClockingOrigin origin, LocalDateTime at) {
        LocalDateTime now = LocalDateTime.now(clock).truncatedTo(ChronoUnit.SECONDS);
        if (!origin.setsItsOwnTime()) {
            if (at != null) throw new IllegalArgumentException("Only a MANUAL clocking can set its time; " + origin + " uses the server clock.");
            return now;
        }
        LocalDateTime given = Objects.requireNonNull(at, "at is required for a MANUAL clocking.").truncatedTo(ChronoUnit.SECONDS);
        if (given.isAfter(now)) throw new IllegalArgumentException("A clocking cannot be in the future (" + given + ").");
        return given;
    }

    private static String requireNoNote(String note) {
        if (note != null && !note.isBlank()) throw new IllegalArgumentException("Only a MANUAL clocking has a note.");
        return null;
    }

    private static void requireValidRange(LocalDate from, LocalDate to) {
        Objects.requireNonNull(from, "from is required.");
        Objects.requireNonNull(to, "to is required.");
        if (to.isBefore(from)) throw new IllegalArgumentException("'to' (" + to + ") is before 'from' (" + from + ").");
        if (ChronoUnit.DAYS.between(from, to) >= MAX_DAYS)
            throw new IllegalArgumentException("A query can cover at most " + MAX_DAYS + " days.");
    }
}
