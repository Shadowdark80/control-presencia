package software.ulpgc.attendance.schedule.architecture.model;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Objects;

public record Shift(String label, LocalDateTime start, LocalDateTime end) {

    public Shift {
        Objects.requireNonNull(label, "Shift label is required.");
        Objects.requireNonNull(start, "Shift start is required.");
        Objects.requireNonNull(end, "Shift end is required.");
        if (!end.isAfter(start)) throw new IllegalArgumentException("A shift must end after it starts.");
    }

    public Duration duration() {
        return Duration.between(start, end);
    }
}
