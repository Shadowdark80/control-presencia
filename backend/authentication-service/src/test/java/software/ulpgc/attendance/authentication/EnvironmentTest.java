package software.ulpgc.attendance.authentication;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.authentication.architecture.model.Role;

import java.util.Map;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class EnvironmentTest {
    private final Environment environment = new Environment(Map.of("PORT", "9090", "EMPTY", " ", "OWNER_USERNAME", "boss",
            "OWNER_EMPLOYEE_ID", new UUID(1, 1).toString(), "OWNER_PASSWORD", "a-fake-password"));

    @Test
    void readsVariablesAndDefaults() {
        assertEquals(9090, environment.number("PORT", 8080));
        assertEquals(120, environment.number("TOKEN_TTL_MINUTES", 120));
        assertTrue(environment.database().isEmpty());
    }

    @Test
    void requiresTheMandatoryVariables() {
        assertThrows(IllegalStateException.class, () -> environment.required("EMPTY"));
    }

    @Test
    void describesTheFirstOwner() {
        assertEquals(Role.OWNER, environment.firstOwner().role());
    }
}
