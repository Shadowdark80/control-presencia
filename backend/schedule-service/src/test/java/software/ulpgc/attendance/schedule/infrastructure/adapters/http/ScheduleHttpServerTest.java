package software.ulpgc.attendance.schedule.infrastructure.adapters.http;

import com.google.gson.Gson;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.schedule.architecture.domain.AssignmentUseCase;
import software.ulpgc.attendance.schedule.architecture.domain.CalendarUseCase;
import software.ulpgc.attendance.schedule.architecture.domain.FakeEmployeeDirectory;
import software.ulpgc.attendance.schedule.architecture.domain.ScheduleUseCase;
import software.ulpgc.attendance.schedule.architecture.domain.WorkdayUseCase;
import software.ulpgc.attendance.schedule.architecture.model.EmployeeStatus;
import software.ulpgc.attendance.schedule.infrastructure.adapters.persistence.InMemoryAssignmentRepository;
import software.ulpgc.attendance.schedule.infrastructure.adapters.persistence.InMemoryCalendarRepository;
import software.ulpgc.attendance.schedule.infrastructure.adapters.persistence.InMemoryScheduleRepository;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.format.DateTimeParseException;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class ScheduleHttpServerTest {
    private static final UUID ANA = UUID.fromString("00000000-0000-0000-0000-00000000000a");
    private static final UUID TEAM = UUID.fromString("00000000-0000-0000-0000-00000000000b");
    private static final String OFFICE = "{\"type\":\"office\",\"name\":\"Oficina\",\"toleranceMinutes\":5,"
            + "\"workDays\":[\"FRIDAY\",\"monday\"],\"slots\":[{\"start\":\"08:00\",\"end\":\"15:00\"}]}";
    private final HttpClient client = HttpClient.newHttpClient();
    private final AtomicInteger ids = new AtomicInteger();
    private ScheduleHttpServer server;

    @BeforeEach
    void start() {
        FakeEmployeeDirectory directory = new FakeEmployeeDirectory().withEmployee(ANA, EmployeeStatus.ACTIVE).withTeam(TEAM, ANA);
        InMemoryAssignmentRepository assignmentRepository = new InMemoryAssignmentRepository();
        ScheduleUseCase schedules = new ScheduleUseCase(new InMemoryScheduleRepository(), this::nextId);
        CalendarUseCase calendars = new CalendarUseCase(new InMemoryCalendarRepository(), this::nextId);
        server = new ScheduleHttpServer(schedules, calendars,
                new AssignmentUseCase(assignmentRepository, schedules, calendars, directory, this::nextId),
                new WorkdayUseCase(assignmentRepository, schedules, calendars, directory), new Gson()).start(0);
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
    void creates_and_reads_every_kind_of_schedule() throws Exception {
        assertResponse(201, "\"id\":\"" + id(1) + "\",\"type\":\"OFFICE\",\"name\":\"Oficina\",\"toleranceMinutes\":5,"
                + "\"workDays\":[\"MONDAY\",\"FRIDAY\"],\"slots\":[{\"start\":\"08:00\",\"end\":\"15:00\"}]", send("POST", "/api/schedules", OFFICE));
        assertResponse(201, "\"type\":\"SPLIT\"", send("POST", "/api/schedules", "{\"type\":\"SPLIT\",\"name\":\"Partido\","
                + "\"workDays\":[\"SUNDAY\"],\"slots\":[{\"start\":\"12:00\",\"end\":\"16:00\"},{\"start\":\"19:30\",\"end\":\"23:30\"}]}"));
        assertResponse(201, "\"cycle\":[{\"label\":\"Noche\",\"start\":\"23:00\",\"end\":\"07:00\"},{\"label\":\"Libre\"}]",
                send("POST", "/api/schedules", "{\"type\":\"ROTATING\",\"name\":\"Rotativo\",\"cycleStart\":\"2026-01-05\","
                        + "\"cycle\":[{\"label\":\"Noche\",\"start\":\"23:00\",\"end\":\"07:00\"},{\"label\":\"Libre\"}]}"));
        assertResponse(201, "\"durationMinutes\":1440,\"everyDays\":4", send("POST", "/api/schedules", "{\"type\":\"ON_CALL\","
                + "\"name\":\"Guardias\",\"firstDuty\":\"2026-01-01\",\"startTime\":\"08:00\",\"durationMinutes\":1440,\"everyDays\":4}"));
        assertResponse(200, "\"name\":\"Oficina\"", send("GET", "/api/schedules/" + id(1), null));
        assertResponse(200, "[{\"id\":\"" + id(4) + "\"", send("GET", "/api/schedules", null));
        assertResponse(409, "already taken", send("POST", "/api/schedules", OFFICE));
    }

    @Test
    void manages_calendars_and_holidays() throws Exception {
        assertResponse(201, "\"name\":\"Canarias\",\"holidays\":[]", send("POST", "/api/calendars", "{\"name\":\"Canarias\"}"));
        assertResponse(200, "\"holidays\":[{\"date\":\"2026-05-30\",\"description\":\"Día de Canarias\"}]",
                send("PUT", "/api/calendars/" + id(1) + "/holidays/2026-05-30", "{\"description\":\"Día de Canarias\"}"));
        assertResponse(409, "already a holiday", send("PUT", "/api/calendars/" + id(1) + "/holidays/2026-05-30", "{\"description\":\"Otro\"}"));
        assertResponse(200, "\"id\":\"" + id(1) + "\"", send("GET", "/api/calendars/" + id(1), null));
        assertResponse(200, "[{\"id\":\"" + id(1) + "\"", send("GET", "/api/calendars", null));
        assertResponse(200, "\"holidays\":[]", send("DELETE", "/api/calendars/" + id(1) + "/holidays/2026-05-30", null));
        assertResponse(404, "no holiday", send("DELETE", "/api/calendars/" + id(1) + "/holidays/2026-05-30", null));
    }

    @Test
    void assigns_schedules_and_answers_the_expected_workdays() throws Exception {
        send("POST", "/api/schedules", OFFICE);
        send("POST", "/api/calendars", "{\"name\":\"Canarias\"}");
        send("PUT", "/api/calendars/" + id(2) + "/holidays/2026-01-06", "{\"description\":\"Reyes\"}");
        String assignment = "{\"assigneeType\":\"team\",\"assigneeId\":\"" + TEAM + "\",\"scheduleId\":\"" + id(1)
                + "\",\"validFrom\":\"2026-01-01\",\"calendarId\":\"" + id(2) + "\"}";
        assertResponse(201, "\"id\":\"" + id(3) + "\",\"assigneeType\":\"TEAM\"", send("POST", "/api/assignments", assignment));
        assertResponse(409, "overlaps", send("POST", "/api/assignments", assignment));
        assertResponse(200, "\"validFrom\":\"2026-01-01\"", send("GET", "/api/assignments/" + id(3), null));
        assertResponse(200, "[{\"id\":\"" + id(3) + "\"", send("GET", "/api/assignments?assigneeId=" + TEAM, null));
        assertResponse(200, "[{\"id\":\"" + id(3) + "\"", send("GET", "/api/assignments", null));
        assertResponse(200, "\"status\":\"WORKING\",\"scheduleId\":\"" + id(1) + "\",\"scheduleName\":\"Oficina\","
                        + "\"scheduleType\":\"OFFICE\",\"toleranceMinutes\":5,\"expectedMinutes\":420,"
                        + "\"shifts\":[{\"label\":\"Workday\",\"start\":\"2026-01-05T08:00\",\"end\":\"2026-01-05T15:00\",\"durationMinutes\":420}]",
                send("GET", "/api/expected-workdays?employeeId=" + ANA + "&from=2026-01-05", null));
        assertResponse(200, "\"status\":\"HOLIDAY\"", send("GET", "/api/expected-workdays?employeeId=" + ANA + "&from=2026-01-06&to=2026-01-07", null));
        assertResponse(200, "\"validTo\":\"2026-01-31\"", send("POST", "/api/assignments/" + id(3) + "/end", "{\"lastDay\":\"2026-01-31\"}"));
        assertResponse(404, "no schedule", send("GET", "/api/expected-workdays?employeeId=" + ANA + "&from=2026-02-01", null));
    }

    @Test
    void bad_requests() throws Exception {
        assertResponse(400, "type is required", send("POST", "/api/schedules", "{\"name\":\"A\"}"));
        assertResponse(400, "\"status\":400", send("POST", "/api/schedules", "{\"type\":\"weekly\",\"name\":\"A\"}"));
        assertResponse(400, "exactly 2 slot", send("POST", "/api/schedules", "{\"type\":\"SPLIT\",\"name\":\"A\",\"workDays\":[\"MONDAY\"],"
                + "\"slots\":[{\"start\":\"12:00\",\"end\":\"16:00\"}]}"));
        assertResponse(400, "Request body is required", send("POST", "/api/calendars", ""));
        assertResponse(400, "\"status\":400", send("POST", "/api/calendars", "{oops"));
        assertResponse(400, "\"status\":400", send("PUT", "/api/calendars/" + UUID.randomUUID() + "/holidays/31-01-2026", "{\"description\":\"A\"}"));
        assertResponse(400, "validFrom is required", send("POST", "/api/assignments", "{\"assigneeType\":\"EMPLOYEE\","
                + "\"assigneeId\":\"" + ANA + "\",\"scheduleId\":\"" + UUID.randomUUID() + "\"}"));
        assertResponse(400, "from is required", send("GET", "/api/expected-workdays?employeeId=" + ANA, null));
        assertResponse(404, "does not exist", send("GET", "/api/schedules/" + UUID.randomUUID(), null));
        assertResponse(404, "does not exist", send("GET", "/api/expected-workdays?employeeId=" + UUID.randomUUID() + "&from=2026-01-01", null));
    }

    @Test
    void maps_standard_exceptions_to_status_codes() {
        assertEquals(400, ErrorHandler.statusOf(new DateTimeParseException("bad", "x", 0)));
        assertEquals(404, ErrorHandler.statusOf(new NoSuchElementException()));
        assertEquals(409, ErrorHandler.statusOf(new IllegalStateException()));
        assertEquals(503, ErrorHandler.statusOf(new UncheckedIOException(new IOException("down"))));
        assertEquals(500, ErrorHandler.statusOf(new RuntimeException()));
    }

    private UUID nextId() {
        return id(ids.incrementAndGet());
    }

    private static UUID id(int number) {
        return UUID.fromString(String.format("00000000-0000-0000-0000-%012d", number));
    }

    private HttpResponse<String> send(String method, String path, String body) throws IOException, InterruptedException {
        HttpRequest.BodyPublisher publisher = body == null ? HttpRequest.BodyPublishers.noBody() : HttpRequest.BodyPublishers.ofString(body);
        HttpRequest request = HttpRequest.newBuilder(URI.create("http://localhost:" + server.port() + path)).method(method, publisher).build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private static void assertResponse(int status, String fragment, HttpResponse<String> response) {
        assertEquals(status, response.statusCode(), response.body());
        assertTrue(response.body().contains(fragment), () -> "Expected '" + fragment + "' in " + response.body());
    }
}
