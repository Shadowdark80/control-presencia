package software.ulpgc.attendance.clocking.architecture.domain;

import software.ulpgc.attendance.clocking.architecture.model.Clocking;
import software.ulpgc.attendance.clocking.architecture.model.Presence;
import software.ulpgc.attendance.clocking.architecture.ports.in.PresenceService;
import software.ulpgc.attendance.clocking.architecture.ports.out.ClockingRepositoryPort;
import software.ulpgc.attendance.clocking.architecture.ports.out.EmployeeDirectoryPort;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

public class PresenceUseCase implements PresenceService {
    private final ClockingRepositoryPort repository;
    private final KnownEmployees employees;

    public PresenceUseCase(ClockingRepositoryPort repository, EmployeeDirectoryPort directory) {
        this.repository = repository;
        this.employees = new KnownEmployees(directory);
    }

    @Override
    public Presence presenceOf(String employeeId) {
        UUID employee = Ids.parse(employeeId, "employeeId");
        employees.requireExisting(employee);
        return Presence.of(employee, repository.findLast(employee));
    }

    @Override
    public List<Presence> present() {
        return repository.findLastOfEachEmployee().stream()
                .filter(Clocking::isEntry)
                .sorted(Comparator.comparing(Clocking::occurredAt))
                .map(last -> new Presence(last.employeeId(), last))
                .toList();
    }
}
