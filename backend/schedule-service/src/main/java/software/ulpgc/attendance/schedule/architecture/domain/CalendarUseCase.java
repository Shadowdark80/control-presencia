package software.ulpgc.attendance.schedule.architecture.domain;

import software.ulpgc.attendance.schedule.architecture.model.Holiday;
import software.ulpgc.attendance.schedule.architecture.model.WorkCalendar;
import software.ulpgc.attendance.schedule.architecture.ports.in.CalendarService;
import software.ulpgc.attendance.schedule.architecture.ports.out.CalendarRepositoryPort;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

public class CalendarUseCase implements CalendarService {
    private final CalendarRepositoryPort repository;
    private final Supplier<UUID> idGenerator;

    public CalendarUseCase(CalendarRepositoryPort repository, Supplier<UUID> idGenerator) {
        this.repository = repository;
        this.idGenerator = idGenerator;
    }

    @Override
    public WorkCalendar create(String name) {
        WorkCalendar calendar = WorkCalendar.createNewWorkCalendar(idGenerator.get(), name);
        repository.findByName(calendar.name()).ifPresent(taken -> {
            throw new IllegalStateException("Calendar name '" + taken.name() + "' is already taken.");
        });
        repository.save(calendar);
        return calendar;
    }

    @Override
    public WorkCalendar get(String calendarId) {
        UUID id = Ids.parse(calendarId, "Calendar id");
        return repository.findById(id).orElseThrow(() -> new NoSuchElementException("Calendar " + calendarId + " does not exist."));
    }

    @Override
    public List<WorkCalendar> list() {
        return repository.findAll();
    }

    @Override
    public WorkCalendar addHoliday(String calendarId, LocalDate date, String description) {
        Holiday holiday = new Holiday(date, description);
        return update(calendarId, calendar -> calendar.withHoliday(holiday));
    }

    @Override
    public WorkCalendar removeHoliday(String calendarId, LocalDate date) {
        return update(calendarId, calendar -> calendar.withoutHoliday(date));
    }

    private WorkCalendar update(String calendarId, UnaryOperator<WorkCalendar> change) {
        WorkCalendar updated = change.apply(get(calendarId));
        repository.save(updated);
        return updated;
    }
}
