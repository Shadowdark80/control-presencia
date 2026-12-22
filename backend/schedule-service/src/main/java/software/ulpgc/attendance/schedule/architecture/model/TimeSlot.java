package software.ulpgc.attendance.schedule.architecture.model;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Objects;

public record TimeSlot(LocalTime start, LocalTime end) {

    public TimeSlot {
        Objects.requireNonNull(start, "Slot start is required.");
        Objects.requireNonNull(end, "Slot end is required.");
        if (start.equals(end)) throw new IllegalArgumentException("A slot cannot start and end at " + start + ".");
    }

    public static TimeSlot of(String start, String end) {
        return new TimeSlot(LocalTime.parse(start), LocalTime.parse(end));
    }

    public boolean crossesMidnight() {
        return end.isBefore(start);
    }

    public Duration duration() {
        Duration duration = Duration.between(start, end);
        return crossesMidnight() ? duration.plusDays(1) : duration;
    }

    public Shift on(LocalDate date, String label) {
        return new Shift(label, date.atTime(start), date.atTime(start).plus(duration()));
    }

    @Override
    public String toString() {
        return start + "-" + end;
    }
}
