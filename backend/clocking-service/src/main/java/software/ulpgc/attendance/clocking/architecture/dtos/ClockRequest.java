package software.ulpgc.attendance.clocking.architecture.dtos;

import software.ulpgc.attendance.clocking.architecture.model.ClockingOrigin;
import software.ulpgc.attendance.clocking.architecture.model.ClockingType;

import java.time.LocalDateTime;
import java.util.Locale;

public record ClockRequest(String employeeId, String type, String origin, String at, String note) {

    public String requiredEmployeeId() {
        return Required.value(employeeId, "employeeId");
    }

    public ClockingType requiredType() {
        return ClockingType.valueOf(Required.value(type, "type").toUpperCase(Locale.ROOT));
    }

    public ClockingOrigin originOrWeb() {
        return origin == null ? ClockingOrigin.WEB : ClockingOrigin.valueOf(origin.toUpperCase(Locale.ROOT));
    }

    public LocalDateTime optionalAt() {
        return at == null ? null : LocalDateTime.parse(at);
    }
}
