package software.ulpgc.attendance.authentication.infrastructure.adapters.employees;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpServer;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.authentication.architecture.model.EmployeeStatus;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class HttpEmployeeDirectoryTest {
    private HttpServer server;

    @BeforeEach
    void start() throws IOException {
        server = HttpServer.create(new InetSocketAddress("localhost", 0), 0);
        server.start();
    }

    @AfterEach
    void stop() {
        server.stop(0);
    }

    private EmployeeStatus statusWhenReplying(int code, String body) {
        server.createContext("/api/employees/", exchange -> {
            exchange.sendResponseHeaders(code, body.length());
            exchange.getResponseBody().write(body.getBytes(StandardCharsets.UTF_8));
            exchange.close();
        });
        return new HttpEmployeeDirectory("http://localhost:" + server.getAddress().getPort(), new Gson()).statusOf(new UUID(1, 1));
    }

    @Test
    void readsAnActiveEmployee() {
        assertEquals(EmployeeStatus.ACTIVE, statusWhenReplying(200, "{\"active\":true}"));
    }

    @Test
    void readsAnInactiveEmployee() {
        assertEquals(EmployeeStatus.INACTIVE, statusWhenReplying(200, "{\"active\":false}"));
    }

    @Test
    void readsAMissingEmployee() {
        assertEquals(EmployeeStatus.NOT_FOUND, statusWhenReplying(404, "{}"));
    }

    @Test
    void reportsAnUnavailableService() {
        assertThrows(UncheckedIOException.class, () -> statusWhenReplying(500, "{}"));
    }
}
