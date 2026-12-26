package software.ulpgc.attendance.clocking.architecture.model;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public record Presence(UUID employeeId, Clocking lastClocking) {
    public static final Duration DUPLICATE_WINDOW = Duration.ofMinutes(2);

    public Presence {
        Objects.requireNonNull(employeeId, "employeeId is required.");
        if (lastClocking != null && !lastClocking.employeeId().equals(employeeId))
            throw new IllegalArgumentException("The last clocking belongs to another employee.");
    }

    public static Presence of(UUID employeeId, Optional<Clocking> lastClocking) {
        return new Presence(employeeId, lastClocking.orElse(null));
    }

    public Optional<Clocking> last() {
        return Optional.ofNullable(lastClocking);
    }

    public boolean isPresent() {
        return lastClocking != null && lastClocking.isEntry();
    }

    public Optional<LocalDateTime> since() {
        return last().filter(Clocking::isEntry).map(Clocking::occurredAt);
    }

    public void requireAccepts(Clocking next) {
        if (!next.employeeId().equals(employeeId))
            throw new IllegalArgumentException("The clocking belongs to another employee.");
        last().ifPresent(last -> requireAfter(last, next));
        if (next.isEntry() && isPresent())
            throw new IllegalStateException("The employee already clocked in at " + lastClocking.occurredAt() + "; clock out first.");
        if (!next.isEntry() && !isPresent())
            throw new IllegalStateException("The employee cannot clock out without a previous clock-in.");
    }

    private static void requireAfter(Clocking last, Clocking next) {
        if (last.type() == next.type() && Duration.between(last.occurredAt(), next.occurredAt()).compareTo(DUPLICATE_WINDOW) < 0)
            throw new IllegalStateException("Duplicate clocking: the employee already clocked " + last.type() + " at "
                    + last.occurredAt() + ".");
        if (!next.occurredAt().isAfter(last.occurredAt()))
            throw new IllegalStateException("A clocking must be later than the last one, at " + last.occurredAt() + ".");
    }
}
