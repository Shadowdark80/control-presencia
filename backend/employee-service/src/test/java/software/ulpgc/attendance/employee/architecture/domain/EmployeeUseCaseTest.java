package software.ulpgc.attendance.employee.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.employee.architecture.model.Employee;
import software.ulpgc.attendance.employee.infrastructure.adapters.persistence.InMemoryEmployeeRepository;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class EmployeeUseCaseTest {
    private static final UUID ID = UUID.fromString("00000000-0000-0000-0000-000000000001");
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-13T16:00:00Z"), ZoneOffset.UTC);
    private final InMemoryEmployeeRepository repository = new InMemoryEmployeeRepository();
    private final EmployeeUseCase employees = new EmployeeUseCase(repository, () -> ID, CLOCK);

    @Test
    void registers_and_stores_an_active_employee() {
        Employee employee = employees.register("EMP-001", "Persona Oficina 1");
        assertEquals(new Employee(ID, "EMP-001", "Persona Oficina 1", true, CLOCK.instant()), employee);
        assertEquals(Optional.of(employee), repository.findById(ID));
    }

    @Test
    void codes_are_unique_ignoring_case() {
        employees.register("EMP-001", "Persona Oficina 1");
        IllegalStateException error = assertThrows(IllegalStateException.class, () -> employees.register("emp-001", "Otra"));
        assertTrue(error.getMessage().contains("already taken"));
    }

    @Test
    void finds_employees_by_id_by_code_and_lists_them() {
        Employee employee = employees.register("EMP-001", "Persona Oficina 1");
        assertEquals(employee, employees.get(ID.toString()));
        assertEquals(employee, employees.findByCode("emp-001"));
        assertEquals(List.of(employee), employees.list());
    }

    @Test
    void deactivates_an_employee_once() {
        employees.register("EMP-001", "Persona Oficina 1");
        assertFalse(employees.deactivate(ID.toString()).active());
        assertFalse(repository.findById(ID).orElseThrow().active());
        assertThrows(IllegalStateException.class, () -> employees.deactivate(ID.toString()));
    }

    @Test
    void reports_missing_employees() {
        assertThrows(NoSuchElementException.class, () -> employees.get(UUID.randomUUID().toString()));
        assertThrows(NoSuchElementException.class, () -> employees.findByCode("NOBODY"));
        assertThrows(NoSuchElementException.class, () -> employees.deactivate(UUID.randomUUID().toString()));
    }

    @Test
    void rejects_incomplete_or_malformed_data() {
        assertThrows(NullPointerException.class, () -> employees.register(null, "Persona"));
        assertThrows(IllegalArgumentException.class, () -> employees.register("x", "Persona"));
        assertThrows(NullPointerException.class, () -> employees.get(null));
        assertThrows(IllegalArgumentException.class, () -> employees.get("not-a-uuid"));
        assertThrows(NullPointerException.class, () -> employees.findByCode(null));
    }
}
