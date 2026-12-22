package software.ulpgc.attendance.schedule.architecture.model;

import java.time.LocalDate;
import java.util.Objects;

public record Holiday(LocalDate date, String description) {

    public Holiday {
        Objects.requireNonNull(date, "Holiday date is required.");
        Objects.requireNonNull(description, "Holiday description is required.");
        if (description.isBlank()) throw new IllegalArgumentException("Holiday description cannot be empty.");
        description = description.strip();
    }
}
