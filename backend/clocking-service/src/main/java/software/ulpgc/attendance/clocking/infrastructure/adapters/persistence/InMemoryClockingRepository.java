package software.ulpgc.attendance.clocking.infrastructure.adapters.persistence;

import software.ulpgc.attendance.clocking.architecture.model.Clocking;
import software.ulpgc.attendance.clocking.architecture.ports.out.ClockingRepositoryPort;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.BinaryOperator;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class InMemoryClockingRepository implements ClockingRepositoryPort {
    private static final Comparator<Clocking> CHRONOLOGICAL = Comparator.comparing(Clocking::occurredAt).thenComparing(Clocking::id);

    private final Map<UUID, Clocking> clockings = new ConcurrentHashMap<>();

    @Override
    public void save(Clocking clocking) {
        if (clockings.putIfAbsent(clocking.id(), clocking) != null)
            throw new IllegalStateException("Clocking " + clocking.id() + " already exists; clockings cannot change.");
    }

    @Override
    public Optional<Clocking> findById(UUID clockingId) {
        return Optional.ofNullable(clockings.get(clockingId));
    }

    @Override
    public Optional<Clocking> findLast(UUID employeeId) {
        return ofEmployee(employeeId).max(CHRONOLOGICAL);
    }

    @Override
    public List<Clocking> findByEmployee(UUID employeeId, LocalDateTime from, LocalDateTime to) {
        return ofEmployee(employeeId).filter(clocking -> isBetween(clocking, from, to)).sorted(CHRONOLOGICAL).toList();
    }

    @Override
    public List<Clocking> findBetween(LocalDateTime from, LocalDateTime to) {
        return clockings.values().stream().filter(clocking -> isBetween(clocking, from, to)).sorted(CHRONOLOGICAL).toList();
    }

    @Override
    public List<Clocking> findLastOfEachEmployee() {
        return clockings.values().stream()
                .collect(Collectors.toMap(Clocking::employeeId, Function.identity(), BinaryOperator.maxBy(CHRONOLOGICAL)))
                .values().stream().sorted(CHRONOLOGICAL).toList();
    }

    private Stream<Clocking> ofEmployee(UUID employeeId) {
        return clockings.values().stream().filter(clocking -> clocking.employeeId().equals(employeeId));
    }

    private static boolean isBetween(Clocking clocking, LocalDateTime from, LocalDateTime to) {
        return !clocking.occurredAt().isBefore(from) && clocking.occurredAt().isBefore(to);
    }
}
