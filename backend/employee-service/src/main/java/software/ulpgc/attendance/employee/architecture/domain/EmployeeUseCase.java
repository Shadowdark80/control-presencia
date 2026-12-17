package software.ulpgc.attendance.employee.architecture.domain;

import software.ulpgc.attendance.employee.architecture.model.Employee;
import software.ulpgc.attendance.employee.architecture.ports.in.EmployeeService;
import software.ulpgc.attendance.employee.architecture.ports.out.EmployeeRepositoryPort;

import java.time.Clock;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Supplier;

public class EmployeeUseCase implements EmployeeService {
    private final EmployeeRepositoryPort repository;
    private final Supplier<UUID> idGenerator;
    private final Clock clock;

    public EmployeeUseCase(EmployeeRepositoryPort repository, Supplier<UUID> idGenerator, Clock clock) {
        this.repository = repository;
        this.idGenerator = idGenerator;
        this.clock = clock;
    }

    @Override
    public Employee register(String code, String fullName) {
        Employee employee = Employee.hireNewEmployee(idGenerator.get(), code, fullName, clock.instant().truncatedTo(ChronoUnit.MICROS));
        requireFree(employee.code());
        repository.save(employee);
        return employee;
    }

    @Override
    public Employee get(String employeeId) {
        UUID id = Ids.parse(employeeId, "Employee id");
        return repository.findById(id).orElseThrow(() -> new NoSuchElementException("Employee " + employeeId + " does not exist."));
    }

    @Override
    public Employee findByCode(String code) {
        Objects.requireNonNull(code, "code is required.");
        return repository.findByCode(code)
                .orElseThrow(() -> new NoSuchElementException("Employee '" + code + "' does not exist."));
    }

    @Override
    public List<Employee> list() {
        return repository.findAll();
    }

    @Override
    public Employee deactivate(String employeeId) {
        Employee inactive = get(employeeId).deactivate();
        repository.save(inactive);
        return inactive;
    }

    private void requireFree(String code) {
        repository.findByCode(code).ifPresent(taken -> {
            throw new IllegalStateException("Employee code '" + taken.code() + "' is already taken.");
        });
    }
}
