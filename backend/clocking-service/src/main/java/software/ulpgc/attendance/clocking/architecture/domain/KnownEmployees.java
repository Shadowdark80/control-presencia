package software.ulpgc.attendance.clocking.architecture.domain;

import software.ulpgc.attendance.clocking.architecture.model.EmployeeStatus;
import software.ulpgc.attendance.clocking.architecture.ports.out.EmployeeDirectoryPort;

import java.util.NoSuchElementException;
import java.util.UUID;

class KnownEmployees {
    private final EmployeeDirectoryPort directory;

    KnownEmployees(EmployeeDirectoryPort directory) {
        this.directory = directory;
    }

    void requireExisting(UUID employeeId) {
        statusOf(employeeId);
    }

    void requireActive(UUID employeeId) {
        if (statusOf(employeeId) == EmployeeStatus.INACTIVE)
            throw new IllegalStateException("Employee " + employeeId + " is inactive and cannot clock.");
    }

    private EmployeeStatus statusOf(UUID employeeId) {
        EmployeeStatus status = directory.statusOf(employeeId);
        if (status == EmployeeStatus.NOT_FOUND) throw new NoSuchElementException("Employee " + employeeId + " does not exist.");
        return status;
    }
}
