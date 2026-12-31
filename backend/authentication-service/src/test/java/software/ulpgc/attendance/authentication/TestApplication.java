package software.ulpgc.attendance.authentication;

import software.ulpgc.attendance.authentication.architecture.model.Identity;
import software.ulpgc.attendance.authentication.architecture.model.NewAccount;
import software.ulpgc.attendance.authentication.architecture.model.Password;
import software.ulpgc.attendance.authentication.architecture.model.Role;
import software.ulpgc.attendance.authentication.architecture.model.Session;
import software.ulpgc.attendance.authentication.architecture.model.Username;
import software.ulpgc.attendance.authentication.infrastructure.adapters.http.Services;
import software.ulpgc.attendance.authentication.infrastructure.adapters.persistence.InMemoryAccountRepository;
import software.ulpgc.attendance.authentication.infrastructure.adapters.persistence.InMemoryEventRepository;
import software.ulpgc.attendance.authentication.infrastructure.adapters.security.JwtTokenIssuer;
import software.ulpgc.attendance.authentication.infrastructure.adapters.security.Pbkdf2PasswordHasher;

import java.time.Duration;
import java.util.UUID;

public class TestApplication {
    public static final String SECRET = "x".repeat(32);
    public static final Password PASSWORD = new Password("a-fake-password");

    public final TestClock clock = new TestClock();
    public final InMemoryEventRepository events = new InMemoryEventRepository();
    public final Services services = new Application(new InMemoryAccountRepository(), events, new FakeEmployeeDirectory(), new Pbkdf2PasswordHasher(1), clock)
            .withFirstOwner(() -> newAccount(FakeEmployeeDirectory.BOSS, "boss", Role.OWNER))
            .services(new JwtTokenIssuer(SECRET, Duration.ofHours(1), clock));

    public static NewAccount newAccount(UUID employeeId, String username, Role role) {
        return new NewAccount(employeeId, new Username(username), PASSWORD, role);
    }

    public Session login(String username) {
        return services.login().login(new Username(username), PASSWORD);
    }

    public Identity owner() {
        return new Identity(FakeEmployeeDirectory.BOSS, new Username("boss"), Role.OWNER);
    }

    public Identity create(UUID employeeId, String username, Role role) {
        return services.accounts().create(owner(), newAccount(employeeId, username, role)).identity();
    }
}
