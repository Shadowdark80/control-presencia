package software.ulpgc.attendance.clocking.architecture.ports.out;

import software.ulpgc.attendance.clocking.architecture.model.EmployeeStatus;

import java.util.UUID;

public interface EmployeeDirectoryPort {
    EmployeeStatus statusOf(UUID employeeId);
}
