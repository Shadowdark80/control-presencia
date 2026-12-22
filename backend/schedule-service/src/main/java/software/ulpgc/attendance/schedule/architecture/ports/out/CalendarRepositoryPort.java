package software.ulpgc.attendance.schedule.architecture.ports.out;

import software.ulpgc.attendance.schedule.architecture.model.WorkCalendar;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CalendarRepositoryPort {
    void save(WorkCalendar calendar);

    Optional<WorkCalendar> findById(UUID calendarId);

    Optional<WorkCalendar> findByName(String name);

    List<WorkCalendar> findAll();
}
