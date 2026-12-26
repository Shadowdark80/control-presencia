package software.ulpgc.attendance.clocking.infrastructure.adapters.employees;

import com.google.gson.Gson;
import software.ulpgc.attendance.clocking.architecture.model.EmployeeStatus;
import software.ulpgc.attendance.clocking.architecture.ports.out.EmployeeDirectoryPort;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.UUID;

public class HttpEmployeeDirectory implements EmployeeDirectoryPort {
    private static final Duration TIMEOUT = Duration.ofSeconds(5);

    private record EmployeeReply(boolean active) {
    }

    private final String baseUrl;
    private final HttpClient client;
    private final Gson gson;

    public HttpEmployeeDirectory(String baseUrl, Gson gson) {
        this.baseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
        this.client = HttpClient.newBuilder().connectTimeout(TIMEOUT).build();
        this.gson = gson;
    }

    @Override
    public EmployeeStatus statusOf(UUID employeeId) {
        String path = "/api/employees/" + employeeId;
        HttpResponse<String> response = send(HttpRequest.newBuilder(URI.create(baseUrl + path)).timeout(TIMEOUT).GET().build());
        return switch (response.statusCode()) {
            case 200 -> gson.fromJson(response.body(), EmployeeReply.class).active() ? EmployeeStatus.ACTIVE : EmployeeStatus.INACTIVE;
            case 404 -> EmployeeStatus.NOT_FOUND;
            default -> throw new UncheckedIOException(new IOException(
                    "employee-service replied " + response.statusCode() + " to " + path + "."));
        };
    }

    private HttpResponse<String> send(HttpRequest request) {
        try {
            return client.send(request, HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw new UncheckedIOException("employee-service is not available: " + e.getMessage(), e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted while calling employee-service.", e);
        }
    }
}
