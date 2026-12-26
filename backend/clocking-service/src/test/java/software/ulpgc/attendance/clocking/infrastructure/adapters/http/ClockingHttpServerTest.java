package software.ulpgc.attendance.clocking.infrastructure.adapters.http;

import com.google.gson.Gson;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.clocking.architecture.domain.ClockingUseCase;
import software.ulpgc.attendance.clocking.architecture.domain.FakeEmployeeDirectory;
import software.ulpgc.attendance.clocking.architecture.domain.PresenceUseCase;
import software.ulpgc.attendance.clocking.architecture.domain.TestClock;
import software.ulpgc.attendance.clocking.architecture.model.EmployeeStatus;
import software.ulpgc.attendance.clocking.infrastructure.adapters.persistence.InMemoryClockingRepository;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeParseException;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class ClockingHttpServerTest {
    private static final UUID ANA = UUID.fromString("00000000-0000-0000-0000-00000000000a");
    private final HttpClient client = HttpClient.newHttpClient();
    private final AtomicInteger ids = new AtomicInteger();
    private final TestClock clock = new TestClock(Instant.parse("2026-01-05T08:00:00Z"), ZoneId.of("Atlantic/Canary"));
    private ClockingHttpServer server;

    @BeforeEach
    void start() {
        FakeEmployeeDirectory directory = new FakeEmployeeDirectory().withEmployee(ANA, EmployeeStatus.ACTIVE);
        InMemoryClockingRepository repository = new InMemoryClockingRepository();
        server = new ClockingHttpServer(new ClockingUseCase(repository, directory, this::nextId, clock),
                new PresenceUseCase(repository, directory), new Gson()).start(0);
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
    void clocks_in_and_out_and_shows_the_presence() throws Exception {
        assertResponse(200, "\"status\":\"ABSENT\"", send("GET", "/api/presence/" + ANA, null));
        assertResponse(201, "\"id\":\"" + id(1) + "\",\"employeeId\":\"" + ANA + "\",\"type\":\"IN\",\"occurredAt\":\"2026-01-05T08:00\","
                + "\"origin\":\"CLOCKING_TERMINAL\",\"recordedAt\":\"2026-01-05T08:00:00Z\"", send("POST", "/api/clockings", clock("in", "clocking_terminal")));
        assertResponse(200, "\"status\":\"PRESENT\",\"since\":\"2026-01-05T08:00\"", send("GET", "/api/presence/" + ANA, null));
        assertResponse(200, "[{\"employeeId\":\"" + ANA + "\"", send("GET", "/api/presence", null));
        assertResponse(409, "Duplicate", send("POST", "/api/clockings", clock("IN", null)));
        clock.advance(Duration.ofMinutes(10));
        assertResponse(409, "already clocked in", send("POST", "/api/clockings", clock("IN", null)));
        clock.advance(Duration.ofHours(7));
        assertResponse(201, "\"type\":\"OUT\",\"occurredAt\":\"2026-01-05T15:10\",\"origin\":\"WEB\"", send("POST", "/api/clockings", clock("OUT", null)));
        assertResponse(409, "Duplicate", send("POST", "/api/clockings", clock("OUT", null)));
        assertResponse(200, "[]", send("GET", "/api/presence", null));
        assertResponse(200, "\"type\":\"IN\"", send("GET", "/api/clockings/" + id(1), null));
        assertResponse(200, "[{\"id\":\"" + id(1) + "\"", send("GET", "/api/clockings?employeeId=" + ANA + "&from=2026-01-05", null));
        assertResponse(200, "\"id\":\"" + id(4) + "\"", send("GET", "/api/clockings?from=2026-01-01&to=2026-01-31", null));
    }

    @Test
    void a_supervisor_fixes_a_forgotten_clock_out() throws Exception {
        send("POST", "/api/clockings", clock("IN", null));
        clock.advance(Duration.ofDays(1));
        assertResponse(201, "\"origin\":\"MANUAL\",\"note\":\"Forgot\"", send("POST", "/api/clockings", "{\"employeeId\":\"" + ANA
                + "\",\"type\":\"OUT\",\"origin\":\"MANUAL\",\"at\":\"2026-01-05T15:00\",\"note\":\"Forgot\"}"));
    }

    @Test
    void bad_requests() throws Exception {
        assertResponse(404, "does not exist", send("POST", "/api/clockings", "{\"employeeId\":\"" + UUID.randomUUID() + "\",\"type\":\"IN\"}"));
        assertResponse(409, "without a previous clock-in", send("POST", "/api/clockings", clock("OUT", null)));
        assertResponse(400, "type is required", send("POST", "/api/clockings", "{\"employeeId\":\"" + ANA + "\"}"));
        assertResponse(400, "employeeId is required", send("POST", "/api/clockings", "{\"type\":\"IN\"}"));
        assertResponse(400, "\"status\":400", send("POST", "/api/clockings", clock("LUNCH", null)));
        assertResponse(400, "Only a MANUAL", send("POST", "/api/clockings", "{\"employeeId\":\"" + ANA + "\",\"type\":\"IN\",\"at\":\"2026-01-05T07:00\"}"));
        assertResponse(400, "needs a note", send("POST", "/api/clockings", "{\"employeeId\":\"" + ANA + "\",\"type\":\"IN\",\"origin\":\"MANUAL\",\"at\":\"2026-01-05T07:00\"}"));
        assertResponse(400, "Request body is required", send("POST", "/api/clockings", ""));
        assertResponse(400, "from is required", send("GET", "/api/clockings?employeeId=" + ANA, null));
        assertResponse(400, "\"status\":400", send("GET", "/api/clockings?from=05-01-2026", null));
        assertResponse(404, "does not exist", send("GET", "/api/clockings/" + UUID.randomUUID(), null));
        assertResponse(404, "does not exist", send("GET", "/api/presence/" + UUID.randomUUID(), null));
    }

    @Test
    void maps_standard_exceptions_to_status_codes() {
        assertEquals(400, ErrorHandler.statusOf(new DateTimeParseException("bad", "x", 0)));
        assertEquals(404, ErrorHandler.statusOf(new NoSuchElementException()));
        assertEquals(409, ErrorHandler.statusOf(new IllegalStateException()));
        assertEquals(503, ErrorHandler.statusOf(new UncheckedIOException(new IOException("down"))));
        assertEquals(500, ErrorHandler.statusOf(new RuntimeException()));
    }

    private static String clock(String type, String origin) {
        return "{\"employeeId\":\"" + ANA + "\",\"type\":\"" + type + "\"" + (origin == null ? "" : ",\"origin\":\"" + origin + "\"") + "}";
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
