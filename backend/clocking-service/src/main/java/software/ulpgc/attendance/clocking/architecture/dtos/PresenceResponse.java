package software.ulpgc.attendance.clocking.architecture.dtos;

import software.ulpgc.attendance.clocking.architecture.model.Presence;

import java.time.LocalDateTime;
import java.util.List;

public record PresenceResponse(String employeeId, String status, String since, ClockingResponse lastClocking) {

    public static PresenceResponse from(Presence presence) {
        return new PresenceResponse(presence.employeeId().toString(), presence.isPresent() ? "PRESENT" : "ABSENT",
                presence.since().map(LocalDateTime::toString).orElse(null),
                presence.last().map(ClockingResponse::from).orElse(null));
    }

    public static List<PresenceResponse> from(List<Presence> presences) {
        return presences.stream().map(PresenceResponse::from).toList();
    }
}
