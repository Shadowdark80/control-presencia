package software.ulpgc.attendance.schedule.infrastructure.adapters.employees;

import com.google.gson.Gson;
import io.javalin.Javalin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.schedule.architecture.model.EmployeeStatus;

import java.io.UncheckedIOException;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class HttpEmployeeDirectoryTest {
    private static final UUID ACTIVE = UUID.randomUUID();
    private static final UUID INACTIVE = UUID.randomUUID();
    private static final UUID TEAM = UUID.randomUUID();
    private static final UUID BROKEN = UUID.randomUUID();
    private Javalin employeeService;
    private HttpEmployeeDirectory directory;

    @BeforeEach
    void start() {
        employeeService = Javalin.create(config -> config.showJavalinBanner = false);
        employeeService.get("/api/employees/" + ACTIVE, ctx -> ctx.result("{\"id\":\"" + ACTIVE + "\",\"active\":true}"));
        employeeService.get("/api/employees/" + INACTIVE, ctx -> ctx.result("{\"id\":\"" + INACTIVE + "\",\"active\":false}"));
        employeeService.get("/api/employees/" + ACTIVE + "/teams", ctx -> ctx.result("[{\"id\":\"" + TEAM + "\",\"name\":\"Oficina\"}]"));
        employeeService.get("/api/teams/" + TEAM, ctx -> ctx.result("{\"id\":\"" + TEAM + "\"}"));
        employeeService.get("/api/employees/" + BROKEN, ctx -> ctx.status(500));
        employeeService.start(0);
        directory = new HttpEmployeeDirectory("http://localhost:" + employeeService.port() + "/", new Gson());
    }

    @AfterEach
    void stop() {
        employeeService.stop();
    }

    @Test
    void reads_employees_and_teams_from_employee_service() {
        assertEquals(EmployeeStatus.ACTIVE, directory.statusOf(ACTIVE));
        assertEquals(EmployeeStatus.INACTIVE, directory.statusOf(INACTIVE));
        assertEquals(EmployeeStatus.NOT_FOUND, directory.statusOf(UUID.randomUUID()));
        assertTrue(directory.teamExists(TEAM));
        assertFalse(directory.teamExists(UUID.randomUUID()));
        assertEquals(Set.of(TEAM), directory.teamsOf(ACTIVE));
        assertEquals(Set.of(), directory.teamsOf(UUID.randomUUID()));
    }

    @Test
    void fails_when_employee_service_fails_or_is_down() {
        assertThrows(UncheckedIOException.class, () -> directory.statusOf(BROKEN));
        int port = employeeService.port();
        employeeService.stop();
        assertThrows(UncheckedIOException.class, () -> new HttpEmployeeDirectory("http://localhost:" + port, new Gson()).statusOf(ACTIVE));
    }
}
