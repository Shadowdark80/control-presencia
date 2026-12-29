package software.ulpgc.attendance.authentication.architecture.ports.out;

import software.ulpgc.attendance.authentication.architecture.model.EmployeeStatus;

import java.util.UUID;

@FunctionalInterface
public interface EmployeeDirectoryPort {
    EmployeeStatus statusOf(UUID employeeId);
}
