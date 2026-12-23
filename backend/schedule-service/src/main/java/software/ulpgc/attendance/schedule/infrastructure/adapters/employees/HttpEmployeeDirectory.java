package software.ulpgc.attendance.schedule.infrastructure.adapters.employees;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import software.ulpgc.attendance.schedule.architecture.model.EmployeeStatus;
import software.ulpgc.attendance.schedule.architecture.ports.out.EmployeeDirectoryPort;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

public class HttpEmployeeDirectory implements EmployeeDirectoryPort {
    private static final Duration TIMEOUT = Duration.ofSeconds(5);
    private static final TypeToken<List<TeamReply>> TEAM_LIST = new TypeToken<>() {
    };

    private record EmployeeReply(boolean active) {
    }

    private record TeamReply(String id) {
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
        return get("/api/employees/" + employeeId)
                .map(body -> gson.fromJson(body, EmployeeReply.class).active() ? EmployeeStatus.ACTIVE : EmployeeStatus.INACTIVE)
                .orElse(EmployeeStatus.NOT_FOUND);
    }

    @Override
    public boolean teamExists(UUID teamId) {
        return get("/api/teams/" + teamId).isPresent();
    }

    @Override
    public Set<UUID> teamsOf(UUID employeeId) {
        return get("/api/employees/" + employeeId + "/teams")
                .map(body -> gson.fromJson(body, TEAM_LIST))
                .orElse(List.of())
                .stream()
                .map(team -> UUID.fromString(team.id()))
                .collect(Collectors.toUnmodifiableSet());
    }

    private Optional<String> get(String path) {
        HttpResponse<String> response = send(HttpRequest.newBuilder(URI.create(baseUrl + path)).timeout(TIMEOUT).GET().build());
        return switch (response.statusCode()) {
            case 200 -> Optional.of(response.body());
            case 404 -> Optional.empty();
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
