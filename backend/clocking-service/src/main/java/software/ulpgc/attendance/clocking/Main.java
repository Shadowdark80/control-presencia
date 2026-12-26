package software.ulpgc.attendance.clocking;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import software.ulpgc.attendance.clocking.architecture.domain.ClockingUseCase;
import software.ulpgc.attendance.clocking.architecture.domain.PresenceUseCase;
import software.ulpgc.attendance.clocking.architecture.ports.out.ClockingRepositoryPort;
import software.ulpgc.attendance.clocking.architecture.ports.out.EmployeeDirectoryPort;
import software.ulpgc.attendance.clocking.infrastructure.adapters.employees.HttpEmployeeDirectory;
import software.ulpgc.attendance.clocking.infrastructure.adapters.http.ClockingHttpServer;
import software.ulpgc.attendance.clocking.infrastructure.adapters.persistence.Database;
import software.ulpgc.attendance.clocking.infrastructure.adapters.persistence.InMemoryClockingRepository;
import software.ulpgc.attendance.clocking.infrastructure.adapters.persistence.JdbcClockingRepository;

import java.time.Clock;
import java.time.ZoneId;
import java.util.Optional;
import java.util.UUID;

public class Main {

    public static void main(String[] args) {
        Gson gson = new GsonBuilder().disableHtmlEscaping().create();
        ClockingRepositoryPort repository = env("DB_URL")
                .map(url -> new Database(url, env("DB_USER").orElse(""), env("DB_PASSWORD").orElse("")))
                .<ClockingRepositoryPort>map(JdbcClockingRepository::new)
                .orElseGet(InMemoryClockingRepository::new);
        EmployeeDirectoryPort directory = new HttpEmployeeDirectory(env("EMPLOYEE_SERVICE_URL").orElse("http://employee-service:8080"), gson);
        Clock clock = Clock.system(ZoneId.of(env("TIME_ZONE").orElse("Atlantic/Canary")));
        new ClockingHttpServer(new ClockingUseCase(repository, directory, UUID::randomUUID, clock),
                new PresenceUseCase(repository, directory), gson)
                .start(Integer.parseInt(env("PORT").orElse("8080")));
    }

    private static Optional<String> env(String name) {
        return Optional.ofNullable(System.getenv(name)).filter(value -> !value.isBlank());
    }
}
