package software.ulpgc.attendance.schedule.architecture.model;

import java.util.Objects;
import java.util.Optional;

public record RotationDay(String label, TimeSlot slot) {

    public RotationDay {
        Objects.requireNonNull(label, "Rotation day label is required.");
        if (label.isBlank()) throw new IllegalArgumentException("Rotation day label cannot be empty.");
        label = label.strip();
    }

    public static RotationDay shift(String label, TimeSlot slot) {
        return new RotationDay(label, Objects.requireNonNull(slot, "slot is required."));
    }

    public static RotationDay dayOff() {
        return new RotationDay("Day off", null);
    }

    public boolean isDayOff() {
        return slot == null;
    }

    public Optional<TimeSlot> workingSlot() {
        return Optional.ofNullable(slot);
    }
}
