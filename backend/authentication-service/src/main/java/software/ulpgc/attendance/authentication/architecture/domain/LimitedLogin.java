package software.ulpgc.attendance.authentication.architecture.domain;

import software.ulpgc.attendance.authentication.architecture.model.FailedLogins;
import software.ulpgc.attendance.authentication.architecture.model.Password;
import software.ulpgc.attendance.authentication.architecture.model.Session;
import software.ulpgc.attendance.authentication.architecture.model.Username;
import software.ulpgc.attendance.authentication.architecture.ports.in.LoginService;

import java.time.Clock;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.RejectedExecutionException;

public class LimitedLogin implements LoginService {
    private final Map<Username, FailedLogins> failures = new ConcurrentHashMap<>();
    private final LoginService inner;
    private final Clock clock;

    public LimitedLogin(LoginService inner, Clock clock) {
        this.inner = inner;
        this.clock = clock;
    }

    @Override
    public Session login(Username username, Password password) {
        requireUnlocked(username);
        Session session = loginCountingFailures(username, password);
        failures.remove(username);
        return session;
    }

    private Session loginCountingFailures(Username username, Password password) {
        try {
            return inner.login(username, password);
        } catch (SecurityException rejected) {
            countFailure(username, clock.instant());
            throw rejected;
        }
    }

    private void countFailure(Username username, Instant now) {
        failures.values().removeIf(failed -> failed.isForgottenAt(now));
        failures.merge(username, FailedLogins.firstAt(now), (failed, first) -> failed.oneMoreAt(now));
    }

    private void requireUnlocked(Username username) {
        FailedLogins failed = failures.get(username);
        if (failed != null && failed.isLockedAt(clock.instant()))
            throw new RejectedExecutionException("Too many failed logins; try again in " + FailedLogins.LOCK_TIME.toMinutes() + " minutes.");
    }
}
