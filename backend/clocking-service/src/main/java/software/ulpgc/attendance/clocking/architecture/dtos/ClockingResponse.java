package software.ulpgc.attendance.clocking.architecture.dtos;

import software.ulpgc.attendance.clocking.architecture.model.Clocking;

import java.util.List;

public record ClockingResponse(String id, String employeeId, String type, String occurredAt, String origin, String note,
                               String recordedAt) {

    public static ClockingResponse from(Clocking clocking) {
        return new ClockingResponse(clocking.id().toString(), clocking.employeeId().toString(), clocking.type().name(),
                clocking.occurredAt().toString(), clocking.origin().name(), clocking.comment().orElse(null),
                clocking.recordedAt().toString());
    }

    public static List<ClockingResponse> from(List<Clocking> clockings) {
        return clockings.stream().map(ClockingResponse::from).toList();
    }
}
