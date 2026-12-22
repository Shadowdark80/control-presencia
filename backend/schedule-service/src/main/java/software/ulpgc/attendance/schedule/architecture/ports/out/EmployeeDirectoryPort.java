package software.ulpgc.attendance.schedule.architecture.ports.out;

import software.ulpgc.attendance.schedule.architecture.model.EmployeeStatus;

import java.util.Set;
import java.util.UUID;

public interface EmployeeDirectoryPort {
    EmployeeStatus statusOf(UUID employeeId);

    boolean teamExists(UUID teamId);

    Set<UUID> teamsOf(UUID employeeId);
}
