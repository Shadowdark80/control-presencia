package software.ulpgc.attendance.schedule.architecture.dtos;

import java.time.LocalDate;

public record EndAssignmentRequest(String lastDay) {

    public LocalDate requiredLastDay() {
        return LocalDate.parse(Required.value(lastDay, "lastDay"));
    }
}
