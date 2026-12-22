package software.ulpgc.attendance.schedule.architecture.dtos;

import software.ulpgc.attendance.schedule.architecture.model.Holiday;

public record HolidayDto(String date, String description) {

    public static HolidayDto from(Holiday holiday) {
        return new HolidayDto(holiday.date().toString(), holiday.description());
    }

    public String requiredDescription() {
        return Required.value(description, "description");
    }
}
