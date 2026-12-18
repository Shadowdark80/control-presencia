package software.ulpgc.attendance.employee.architecture.model;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class EmployeeTest {
    private static final Instant NOW = Instant.parse("2026-12-13T16:00:00Z");

    @Test
    void a_hired_employee_is_active_and_keeps_the_trimmed_name() {
        Employee employee = Employee.hireNewEmployee(UUID.randomUUID(), "emp-001", "  Persona Oficina 1 ", NOW);
        assertTrue(employee.active());
        assertEquals("Persona Oficina 1", employee.fullName());
        assertEquals("EMP-001", employee.normalizedCode());
    }

    @Test
    void deactivating_keeps_the_identity_and_can_only_happen_once() {
        Employee employee = Employee.hireNewEmployee(UUID.randomUUID(), "EMP-001", "Persona", NOW);
        Employee inactive = employee.deactivate();
        assertFalse(inactive.active());
        assertEquals(employee.id(), inactive.id());
        assertThrows(IllegalStateException.class, inactive::deactivate);
    }

    @Test
    void rejects_incomplete_or_malformed_data() {
        UUID id = UUID.randomUUID();
        assertThrows(NullPointerException.class, () -> Employee.hireNewEmployee(null, "EMP-001", "Persona", NOW));
        assertThrows(NullPointerException.class, () -> Employee.hireNewEmployee(id, null, "Persona", NOW));
        assertThrows(NullPointerException.class, () -> Employee.hireNewEmployee(id, "EMP-001", null, NOW));
        assertThrows(NullPointerException.class, () -> Employee.hireNewEmployee(id, "EMP-001", "Persona", null));
        assertThrows(IllegalArgumentException.class, () -> Employee.hireNewEmployee(id, "E1", "Persona", NOW));
        assertThrows(IllegalArgumentException.class, () -> Employee.hireNewEmployee(id, "EMP 001", "Persona", NOW));
        assertThrows(IllegalArgumentException.class, () -> Employee.hireNewEmployee(id, "EMP-001", "   ", NOW));
        assertThrows(IllegalArgumentException.class, () -> Employee.hireNewEmployee(id, "EMP-001", "x".repeat(81), NOW));
    }
}
