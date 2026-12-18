package software.ulpgc.attendance.employee.infrastructure.adapters.http;

import com.google.gson.Gson;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.employee.architecture.domain.EmployeeUseCase;
import software.ulpgc.attendance.employee.architecture.domain.TeamUseCase;
import software.ulpgc.attendance.employee.infrastructure.adapters.persistence.InMemoryEmployeeRepository;
import software.ulpgc.attendance.employee.infrastructure.adapters.persistence.InMemoryTeamRepository;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Clock;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class EmployeeHttpServerTest {
    private static final UUID EMPLOYEE = UUID.fromString("00000000-0000-0000-0000-00000000000a");
    private static final UUID TEAM = UUID.fromString("00000000-0000-0000-0000-00000000000b");
    private final HttpClient client = HttpClient.newHttpClient();
    private EmployeeHttpServer server;

    @BeforeEach
    void start() {
        EmployeeUseCase employees = new EmployeeUseCase(new InMemoryEmployeeRepository(), () -> EMPLOYEE, Clock.systemUTC());
        TeamUseCase teams = new TeamUseCase(new InMemoryTeamRepository(), employees, () -> TEAM, Clock.systemUTC());
        server = new EmployeeHttpServer(employees, teams, new Gson()).start(0);
    }

    @AfterEach
    void stop() {
        server.stop();
    }

    @Test
    void health_check_answers_up() throws Exception {
        assertResponse(200, "UP", send("GET", "/health", null));
    }

    @Test
    void registers_finds_and_lists_employees() throws Exception {
        assertResponse(201, "\"id\":\"" + EMPLOYEE + "\",\"code\":\"EMP-001\",\"fullName\":\"Ana\",\"active\":true", createAna());
        assertResponse(200, "\"code\":\"EMP-001\"", send("GET", "/api/employees/" + EMPLOYEE, null));
        assertResponse(200, "\"id\":\"" + EMPLOYEE + "\"", send("GET", "/api/employees?code=emp-001", null));
        assertResponse(200, "[{\"id\":\"" + EMPLOYEE + "\"", send("GET", "/api/employees", null));
    }

    @Test
    void deactivates_an_employee() throws Exception {
        createAna();
        assertResponse(200, "\"active\":false", send("POST", "/api/employees/" + EMPLOYEE + "/deactivation", null));
        assertResponse(409, "already inactive", send("POST", "/api/employees/" + EMPLOYEE + "/deactivation", null));
    }

    @Test
    void manages_teams_and_their_members() throws Exception {
        createAna();
        assertResponse(201, "\"id\":\"" + TEAM + "\",\"name\":\"Oficina\",\"members\":[]", send("POST", "/api/teams", "{\"name\":\"Oficina\"}"));
        assertResponse(200, "\"members\":[\"" + EMPLOYEE + "\"]", send("PUT", "/api/teams/" + TEAM + "/members/" + EMPLOYEE, null));
        assertResponse(200, "[{\"id\":\"" + TEAM + "\"", send("GET", "/api/employees/" + EMPLOYEE + "/teams", null));
        assertResponse(200, "\"name\":\"Oficina\"", send("GET", "/api/teams/" + TEAM, null));
        assertResponse(200, "[{\"id\":\"" + TEAM + "\"", send("GET", "/api/teams", null));
        assertResponse(200, "\"members\":[]", send("DELETE", "/api/teams/" + TEAM + "/members/" + EMPLOYEE, null));
    }

    @Test
    void bad_requests() throws Exception {
        assertResponse(400, "code is required", send("POST", "/api/employees", "{\"fullName\":\"Ana\"}"));
        assertResponse(400, "fullName is required", send("POST", "/api/employees", "{\"code\":\"EMP-001\"}"));
        assertResponse(400, "Request body is required", send("POST", "/api/employees", ""));
        assertResponse(400, "\"status\":400", send("POST", "/api/employees", "{oops"));
        assertResponse(400, "Invalid code", send("POST", "/api/employees", "{\"code\":\"a b\",\"fullName\":\"Ana\"}"));
        assertResponse(400, "name is required", send("POST", "/api/teams", "{}"));
        assertResponse(400, "\"status\":400", send("GET", "/api/employees/not-a-uuid", null));
    }

    @Test
    void unknown_resources_are_not_found() throws Exception {
        assertResponse(404, "does not exist", send("GET", "/api/employees/" + UUID.randomUUID(), null));
        assertResponse(404, "does not exist", send("GET", "/api/employees?code=NOBODY", null));
        assertResponse(404, "does not exist", send("GET", "/api/teams/" + UUID.randomUUID(), null));
        assertResponse(404, "does not exist", send("GET", "/api/employees/" + UUID.randomUUID() + "/teams", null));
    }

    @Test
    void duplicates_are_a_conflict() throws Exception {
        createAna();
        assertResponse(409, "already taken", send("POST", "/api/employees", "{\"code\":\"emp-001\",\"fullName\":\"Otra\"}"));
        send("POST", "/api/teams", "{\"name\":\"Oficina\"}");
        assertResponse(409, "already taken", send("POST", "/api/teams", "{\"name\":\"OFICINA\"}"));
    }

    @Test
    void unexpected_errors_are_internal_server_errors() {
        assertEquals(500, ErrorHandler.statusOf(new RuntimeException("boom")));
    }

    private HttpResponse<String> createAna() throws IOException, InterruptedException {
        return send("POST", "/api/employees", "{\"code\":\"EMP-001\",\"fullName\":\"Ana\"}");
    }

    private HttpResponse<String> send(String method, String path, String body) throws IOException, InterruptedException {
        HttpRequest.BodyPublisher publisher = body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(body);
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + server.port() + path)).method(method, publisher).build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private void assertResponse(int status, String fragment, HttpResponse<String> response) {
        assertEquals(status, response.statusCode(), response.body());
        assertTrue(response.body().contains(fragment), response.body());
        assertEquals("application/json", response.headers().firstValue("Content-Type").orElse(""));
    }
}
