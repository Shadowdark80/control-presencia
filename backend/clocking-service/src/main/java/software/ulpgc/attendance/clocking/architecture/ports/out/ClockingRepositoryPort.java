package software.ulpgc.attendance.clocking.architecture.ports.out;

import software.ulpgc.attendance.clocking.architecture.model.Clocking;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ClockingRepositoryPort {
    void save(Clocking clocking);

    Optional<Clocking> findById(UUID clockingId);

    Optional<Clocking> findLast(UUID employeeId);

    List<Clocking> findByEmployee(UUID employeeId, LocalDateTime from, LocalDateTime to);

    List<Clocking> findBetween(LocalDateTime from, LocalDateTime to);

    List<Clocking> findLastOfEachEmployee();
}
