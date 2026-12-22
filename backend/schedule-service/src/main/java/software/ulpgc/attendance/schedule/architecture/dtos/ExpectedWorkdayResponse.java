package software.ulpgc.attendance.schedule.architecture.dtos;

import software.ulpgc.attendance.schedule.architecture.model.ExpectedWorkday;
import software.ulpgc.attendance.schedule.architecture.model.Schedule;

import java.util.List;

public record ExpectedWorkdayResponse(String employeeId, String date, String status, String scheduleId,
                                      String scheduleName, String scheduleType, Integer toleranceMinutes,
                                      long expectedMinutes, List<ShiftDto> shifts, String holiday) {

    public static ExpectedWorkdayResponse from(ExpectedWorkday workday) {
        Schedule schedule = workday.assignedSchedule().orElse(null);
        return new ExpectedWorkdayResponse(workday.employeeId().toString(), workday.date().toString(), workday.status().name(),
                schedule == null ? null : schedule.id().toString(),
                schedule == null ? null : schedule.name(),
                schedule == null ? null : schedule.type().name(),
                schedule == null ? null : (int) schedule.tolerance().toMinutes(),
                workday.expectedDuration().toMinutes(),
                workday.shifts().stream().map(ShiftDto::from).toList(),
                workday.holidayName().orElse(null));
    }

    public static List<ExpectedWorkdayResponse> from(List<ExpectedWorkday> workdays) {
        return workdays.stream().map(ExpectedWorkdayResponse::from).toList();
    }
}
