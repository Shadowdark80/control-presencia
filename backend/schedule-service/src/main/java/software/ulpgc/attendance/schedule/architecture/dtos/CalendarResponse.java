package software.ulpgc.attendance.schedule.architecture.dtos;

import software.ulpgc.attendance.schedule.architecture.model.Holiday;
import software.ulpgc.attendance.schedule.architecture.model.WorkCalendar;

import java.util.Comparator;
import java.util.List;

public record CalendarResponse(String id, String name, List<HolidayDto> holidays) {

    public static CalendarResponse from(WorkCalendar calendar) {
        List<HolidayDto> holidays = calendar.holidays().stream()
                .sorted(Comparator.comparing(Holiday::date))
                .map(HolidayDto::from)
                .toList();
        return new CalendarResponse(calendar.id().toString(), calendar.name(), holidays);
    }

    public static List<CalendarResponse> from(List<WorkCalendar> calendars) {
        return calendars.stream().map(CalendarResponse::from).toList();
    }
}
