package software.ulpgc.attendance.schedule.architecture.dtos;

import software.ulpgc.attendance.schedule.architecture.model.Shift;

public record ShiftDto(String label, String start, String end, long durationMinutes) {

    public static ShiftDto from(Shift shift) {
        return new ShiftDto(shift.label(), shift.start().toString(), shift.end().toString(), shift.duration().toMinutes());
    }
}
