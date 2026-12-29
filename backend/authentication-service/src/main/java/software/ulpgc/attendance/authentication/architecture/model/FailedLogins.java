package software.ulpgc.attendance.authentication.architecture.model;

import java.time.Duration;
import java.time.Instant;

public record FailedLogins(int count, Instant last) {
    public static final int MAX_FAILURES = 5;
    public static final Duration LOCK_TIME = Duration.ofMinutes(15);

    public static FailedLogins firstAt(Instant now) {
        return new FailedLogins(1, now);
    }

    public FailedLogins oneMoreAt(Instant now) {
        return isForgottenAt(now) ? firstAt(now) : new FailedLogins(count + 1, now);
    }

    public boolean isLockedAt(Instant now) {
        return count >= MAX_FAILURES && !isForgottenAt(now);
    }

    public boolean isForgottenAt(Instant now) {
        return !now.isBefore(last.plus(LOCK_TIME));
    }
}
