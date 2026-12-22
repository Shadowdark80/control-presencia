package software.ulpgc.attendance.schedule.architecture.ports.in;

import software.ulpgc.attendance.schedule.architecture.model.WorkCalendar;

import java.time.LocalDate;
import java.util.List;

public interface CalendarService {
    WorkCalendar create(String name);

    WorkCalendar get(String calendarId);

    List<WorkCalendar> list();

    WorkCalendar addHoliday(String calendarId, LocalDate date, String description);

    WorkCalendar removeHoliday(String calendarId, LocalDate date);
}
