package software.ulpgc.attendance.schedule.architecture.dtos;

import software.ulpgc.attendance.schedule.architecture.model.AssigneeType;

import java.time.LocalDate;
import java.util.Locale;

public record CreateAssignmentRequest(String assigneeType, String assigneeId, String scheduleId, String validFrom,
                                      String validTo, String calendarId) {

    public AssigneeType requiredAssigneeType() {
        return AssigneeType.valueOf(Required.value(assigneeType, "assigneeType").toUpperCase(Locale.ROOT));
    }

    public String requiredAssigneeId() {
        return Required.value(assigneeId, "assigneeId");
    }

    public String requiredScheduleId() {
        return Required.value(scheduleId, "scheduleId");
    }

    public LocalDate requiredValidFrom() {
        return LocalDate.parse(Required.value(validFrom, "validFrom"));
    }

    public LocalDate optionalValidTo() {
        return validTo == null ? null : LocalDate.parse(validTo);
    }
}
