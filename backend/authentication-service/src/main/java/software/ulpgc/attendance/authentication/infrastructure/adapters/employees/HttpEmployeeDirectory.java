package software.ulpgc.attendance.authentication.infrastructure.adapters.employees;

import com.google.gson.Gson;
import software.ulpgc.attendance.authentication.architecture.model.EmployeeStatus;
import software.ulpgc.attendance.authentication.architecture.ports.out.EmployeeDirectoryPort;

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
    private final Gson gson;
    private final HttpClient client = HttpClient.newBuilder().connectTimeout(TIMEOUT).build();

    public HttpEmployeeDirectory(String baseUrl, Gson gson) {
        this.baseUrl = baseUrl;
        this.gson = gson;
    }

    @Override
    public EmployeeStatus statusOf(UUID employeeId) {
        HttpResponse<String> response = get("/api/employees/" + employeeId);
        return switch (response.statusCode()) {
            case 200 -> gson.fromJson(response.body(), EmployeeReply.class).active() ? EmployeeStatus.ACTIVE : EmployeeStatus.INACTIVE;
            case 404 -> EmployeeStatus.NOT_FOUND;
            default -> throw unavailable(new IOException("status " + response.statusCode()));
        };
    }

    private HttpResponse<String> get(String path) {
        try {
            return client.send(HttpRequest.newBuilder(URI.create(baseUrl + path)).timeout(TIMEOUT).build(), HttpResponse.BodyHandlers.ofString());
        } catch (IOException e) {
            throw unavailable(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw unavailable(new IOException(e));
        }
    }

    private static UncheckedIOException unavailable(IOException cause) {
        return new UncheckedIOException("employee-service is not available: " + cause.getMessage(), cause);
    }
}
