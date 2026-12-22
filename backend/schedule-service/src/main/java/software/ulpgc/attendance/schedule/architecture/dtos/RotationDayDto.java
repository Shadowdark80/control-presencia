package software.ulpgc.attendance.schedule.architecture.dtos;

import software.ulpgc.attendance.schedule.architecture.model.RotationDay;
import software.ulpgc.attendance.schedule.architecture.model.TimeSlot;

public record RotationDayDto(String label, String start, String end) {

    public static RotationDayDto from(RotationDay day) {
        return day.workingSlot()
                .map(slot -> new RotationDayDto(day.label(), slot.start().toString(), slot.end().toString()))
                .orElseGet(() -> new RotationDayDto(day.label(), null, null));
    }

    public RotationDay toRotationDay() {
        if (start == null && end == null) return new RotationDay(label == null ? "Day off" : label, null);
        return RotationDay.shift(Required.value(label, "Rotation day label"),
                TimeSlot.of(Required.value(start, "Rotation day start"), Required.value(end, "Rotation day end")));
    }
}
