package software.ulpgc.attendance.employee.infrastructure.adapters.persistence;

import software.ulpgc.attendance.employee.architecture.model.Employee;
import software.ulpgc.attendance.employee.architecture.ports.out.EmployeeRepositoryPort;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryEmployeeRepository implements EmployeeRepositoryPort {
    private final Map<UUID, Employee> employees = new ConcurrentHashMap<>();

    @Override
    public void save(Employee employee) {
        employees.put(employee.id(), employee);
    }

    @Override
    public Optional<Employee> findById(UUID employeeId) {
        return Optional.ofNullable(employees.get(employeeId));
    }

    @Override
    public Optional<Employee> findByCode(String code) {
        return employees.values().stream()
                .filter(employee -> employee.normalizedCode().equals(Employee.normalize(code)))
                .findFirst();
    }

    @Override
    public List<Employee> findAll() {
        return employees.values().stream().sorted(Comparator.comparing(Employee::normalizedCode)).toList();
    }
}
