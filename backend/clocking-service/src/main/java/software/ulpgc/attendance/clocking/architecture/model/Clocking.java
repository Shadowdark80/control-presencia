package software.ulpgc.attendance.clocking.architecture.model;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public record Clocking(UUID id, UUID employeeId, ClockingType type, LocalDateTime occurredAt, ClockingOrigin origin,
                       String note, Instant recordedAt) {
    private static final int MAX_NOTE_LENGTH = 200;

    public Clocking {
        Objects.requireNonNull(id, "Clocking id is required.");
        Objects.requireNonNull(employeeId, "employeeId is required.");
        Objects.requireNonNull(type, "type is required.");
        Objects.requireNonNull(occurredAt, "occurredAt is required.");
        Objects.requireNonNull(origin, "origin is required.");
        Objects.requireNonNull(recordedAt, "recordedAt is required.");
        note = note == null || note.isBlank() ? null : note.strip();
        if (note != null && note.length() > MAX_NOTE_LENGTH)
            throw new IllegalArgumentException("A note can have at most " + MAX_NOTE_LENGTH + " characters.");
        if (origin.setsItsOwnTime() && note == null)
            throw new IllegalArgumentException("A MANUAL clocking needs a note that explains it.");
    }

    public Optional<String> comment() {
        return Optional.ofNullable(note);
    }

    public boolean isEntry() {
        return type == ClockingType.IN;
    }
}
