package software.ulpgc.attendance.schedule.infrastructure.adapters.persistence;

import software.ulpgc.attendance.schedule.architecture.model.WorkCalendar;
import software.ulpgc.attendance.schedule.architecture.ports.out.CalendarRepositoryPort;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryCalendarRepository implements CalendarRepositoryPort {
    private final Map<UUID, WorkCalendar> calendars = new ConcurrentHashMap<>();

    @Override
    public void save(WorkCalendar calendar) {
        calendars.put(calendar.id(), calendar);
    }

    @Override
    public Optional<WorkCalendar> findById(UUID calendarId) {
        return Optional.ofNullable(calendars.get(calendarId));
    }

    @Override
    public Optional<WorkCalendar> findByName(String name) {
        return calendars.values().stream()
                .filter(calendar -> calendar.normalizedName().equals(WorkCalendar.normalize(name)))
                .findFirst();
    }

    @Override
    public List<WorkCalendar> findAll() {
        return calendars.values().stream().sorted(Comparator.comparing(WorkCalendar::normalizedName)).toList();
    }
}
