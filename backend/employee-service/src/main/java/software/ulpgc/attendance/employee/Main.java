package software.ulpgc.attendance.employee;

import com.google.gson.GsonBuilder;
import software.ulpgc.attendance.employee.architecture.domain.EmployeeUseCase;
import software.ulpgc.attendance.employee.architecture.domain.TeamUseCase;
import software.ulpgc.attendance.employee.architecture.ports.out.EmployeeRepositoryPort;
import software.ulpgc.attendance.employee.architecture.ports.out.TeamRepositoryPort;
import software.ulpgc.attendance.employee.infrastructure.adapters.http.EmployeeHttpServer;
import software.ulpgc.attendance.employee.infrastructure.adapters.persistence.Database;
import software.ulpgc.attendance.employee.infrastructure.adapters.persistence.InMemoryEmployeeRepository;
import software.ulpgc.attendance.employee.infrastructure.adapters.persistence.InMemoryTeamRepository;
import software.ulpgc.attendance.employee.infrastructure.adapters.persistence.JdbcEmployeeRepository;
import software.ulpgc.attendance.employee.infrastructure.adapters.persistence.JdbcTeamRepository;

import java.time.Clock;
import java.util.Optional;
import java.util.UUID;

public class Main {

    public static void main(String[] args) {
        Optional<Database> database = env("DB_URL")
                .map(url -> new Database(url, env("DB_USER").orElse(""), env("DB_PASSWORD").orElse("")));
        EmployeeUseCase employees = new EmployeeUseCase(employeeRepository(database), UUID::randomUUID, Clock.systemUTC());
        TeamUseCase teams = new TeamUseCase(teamRepository(database), employees, UUID::randomUUID, Clock.systemUTC());
        new EmployeeHttpServer(employees, teams, new GsonBuilder().disableHtmlEscaping().create())
                .start(Integer.parseInt(env("PORT").orElse("8080")));
    }

    private static EmployeeRepositoryPort employeeRepository(Optional<Database> database) {
        return database.<EmployeeRepositoryPort>map(JdbcEmployeeRepository::new).orElseGet(InMemoryEmployeeRepository::new);
    }

    private static TeamRepositoryPort teamRepository(Optional<Database> database) {
        return database.<TeamRepositoryPort>map(JdbcTeamRepository::new).orElseGet(InMemoryTeamRepository::new);
    }

    private static Optional<String> env(String name) {
        return Optional.ofNullable(System.getenv(name)).filter(value -> !value.isBlank());
    }
}
