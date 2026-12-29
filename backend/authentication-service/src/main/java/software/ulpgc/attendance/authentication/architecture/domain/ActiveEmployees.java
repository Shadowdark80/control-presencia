package software.ulpgc.attendance.authentication.architecture.domain;

import software.ulpgc.attendance.authentication.architecture.model.EmployeeStatus;
import software.ulpgc.attendance.authentication.architecture.ports.out.EmployeeDirectoryPort;

import java.util.NoSuchElementException;
import java.util.UUID;

public class ActiveEmployees {
    private final EmployeeDirectoryPort directory;

    public ActiveEmployees(EmployeeDirectoryPort directory) {
        this.directory = directory;
    }

    public void requireActive(UUID employeeId) {
        EmployeeStatus status = directory.statusOf(employeeId);
        if (status == EmployeeStatus.NOT_FOUND) throw new NoSuchElementException("Employee " + employeeId + " does not exist.");
        if (status == EmployeeStatus.INACTIVE) throw new IllegalStateException("Employee " + employeeId + " is inactive.");
    }
}
