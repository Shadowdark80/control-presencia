package software.ulpgc.attendance.schedule.architecture.dtos;

import software.ulpgc.attendance.schedule.architecture.model.TimeSlot;

public record TimeSlotDto(String start, String end) {

    public static TimeSlotDto from(TimeSlot slot) {
        return new TimeSlotDto(slot.start().toString(), slot.end().toString());
    }

    public TimeSlot toTimeSlot() {
        return TimeSlot.of(Required.value(start, "Slot start"), Required.value(end, "Slot end"));
    }
}
