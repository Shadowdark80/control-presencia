package software.ulpgc.attendance.employee.architecture.ports.out;

import software.ulpgc.attendance.employee.architecture.model.Employee;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface EmployeeRepositoryPort {
    void save(Employee employee);

    Optional<Employee> findById(UUID employeeId);

    Optional<Employee> findByCode(String code);

    List<Employee> findAll();
}
