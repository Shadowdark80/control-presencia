package software.ulpgc.attendance.authentication;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import software.ulpgc.attendance.authentication.architecture.ports.out.AccountRepositoryPort;
import software.ulpgc.attendance.authentication.architecture.ports.out.EventRepositoryPort;
import software.ulpgc.attendance.authentication.architecture.ports.out.TokenIssuer;
import software.ulpgc.attendance.authentication.infrastructure.adapters.employees.HttpEmployeeDirectory;
import software.ulpgc.attendance.authentication.infrastructure.adapters.http.AuthenticationHttpServer;
import software.ulpgc.attendance.authentication.infrastructure.adapters.http.Services;
import software.ulpgc.attendance.authentication.infrastructure.adapters.persistence.Database;
import software.ulpgc.attendance.authentication.infrastructure.adapters.persistence.InMemoryAccountRepository;
import software.ulpgc.attendance.authentication.infrastructure.adapters.persistence.InMemoryEventRepository;
import software.ulpgc.attendance.authentication.infrastructure.adapters.persistence.JdbcAccountRepository;
import software.ulpgc.attendance.authentication.infrastructure.adapters.persistence.JdbcEventRepository;
import software.ulpgc.attendance.authentication.infrastructure.adapters.persistence.SchemaMigration;
import software.ulpgc.attendance.authentication.infrastructure.adapters.security.JwtTokenIssuer;
import software.ulpgc.attendance.authentication.infrastructure.adapters.security.Pbkdf2PasswordHasher;

import java.time.Clock;
import java.time.Duration;
import java.util.Optional;

public class Main {
    private static final Clock CLOCK = Clock.systemUTC();
    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();

    public static void main(String[] args) {
        Environment environment = new Environment(System.getenv());
        Services services = application(environment).withFirstOwner(environment::firstOwner).services(tokens(environment));
        new AuthenticationHttpServer(services, GSON).start(environment.number("PORT", 8080));
    }

    private static Application application(Environment environment) {
        Optional<Database> database = environment.database().map(SchemaMigration::apply);
        return new Application(
                database.<AccountRepositoryPort>map(JdbcAccountRepository::new).orElseGet(InMemoryAccountRepository::new),
                database.<EventRepositoryPort>map(JdbcEventRepository::new).orElseGet(InMemoryEventRepository::new),
                new HttpEmployeeDirectory(environment.optional("EMPLOYEE_SERVICE_URL").orElse("http://employee-service:8080"), GSON),
                new Pbkdf2PasswordHasher(Pbkdf2PasswordHasher.DEFAULT_ITERATIONS), CLOCK);
    }

    private static TokenIssuer tokens(Environment environment) {
        return new JwtTokenIssuer(environment.required("TOKEN_SECRET"), Duration.ofMinutes(environment.number("TOKEN_TTL_MINUTES", 120)), CLOCK);
    }
}
