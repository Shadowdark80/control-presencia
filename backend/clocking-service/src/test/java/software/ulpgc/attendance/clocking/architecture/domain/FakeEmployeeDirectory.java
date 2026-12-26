package software.ulpgc.attendance.clocking.architecture.domain;

import software.ulpgc.attendance.clocking.architecture.model.EmployeeStatus;
import software.ulpgc.attendance.clocking.architecture.ports.out.EmployeeDirectoryPort;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class FakeEmployeeDirectory implements EmployeeDirectoryPort {
    private final Map<UUID, EmployeeStatus> employees = new HashMap<>();

    public FakeEmployeeDirectory withEmployee(UUID employeeId, EmployeeStatus status) {
        employees.put(employeeId, status);
        return this;
    }

    @Override
    public EmployeeStatus statusOf(UUID employeeId) {
        return employees.getOrDefault(employeeId, EmployeeStatus.NOT_FOUND);
    }
}
