package software.ulpgc.attendance.schedule.architecture.model;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Locale;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public record WorkCalendar(UUID id, String name, Set<Holiday> holidays) {
    private static final int MAX_NAME_LENGTH = 60;

    public WorkCalendar {
        Objects.requireNonNull(id, "Calendar id is required.");
        Objects.requireNonNull(name, "name is required.");
        name = name.strip();
        if (name.isEmpty() || name.length() > MAX_NAME_LENGTH)
            throw new IllegalArgumentException("Calendar name must have between 1 and " + MAX_NAME_LENGTH + " characters.");
        holidays = Set.copyOf(Objects.requireNonNull(holidays, "holidays are required."));
        if (holidays.stream().map(Holiday::date).distinct().count() != holidays.size())
            throw new IllegalArgumentException("A calendar cannot have two holidays on the same date.");
    }

    public static WorkCalendar createNewWorkCalendar(UUID id, String name) {
        return new WorkCalendar(id, name, Set.of());
    }

    public static String normalize(String name) {
        return name.strip().toLowerCase(Locale.ROOT);
    }

    public String normalizedName() {
        return normalize(name);
    }

    public Optional<Holiday> isHolidayOn(LocalDate date) {
        return holidays.stream().filter(holiday -> holiday.date().equals(date)).findFirst();
    }

    public WorkCalendar withHoliday(Holiday holiday) {
        isHolidayOn(holiday.date()).ifPresent(taken -> {
            throw new IllegalStateException("There is already a holiday on " + taken.date() + ": " + taken.description() + ".");
        });
        Set<Holiday> updated = new HashSet<>(holidays);
        updated.add(holiday);
        return new WorkCalendar(id, name, updated);
    }

    public WorkCalendar withoutHoliday(LocalDate date) {
        Holiday holiday = isHolidayOn(date).orElseThrow(() -> new NoSuchElementException("There is no holiday on " + date + "."));
        Set<Holiday> updated = new HashSet<>(holidays);
        updated.remove(holiday);
        return new WorkCalendar(id, name, updated);
    }
}
