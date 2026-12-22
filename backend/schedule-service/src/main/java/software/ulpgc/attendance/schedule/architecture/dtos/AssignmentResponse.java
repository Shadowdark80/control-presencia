package software.ulpgc.attendance.schedule.architecture.dtos;

import software.ulpgc.attendance.schedule.architecture.model.Assignment;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public record AssignmentResponse(String id, String assigneeType, String assigneeId, String scheduleId, String validFrom,
                                 String validTo, String calendarId) {

    public static AssignmentResponse from(Assignment assignment) {
        return new AssignmentResponse(assignment.id().toString(), assignment.assigneeType().name(),
                assignment.assigneeId().toString(), assignment.scheduleId().toString(), assignment.validFrom().toString(),
                assignment.end().map(LocalDate::toString).orElse(null),
                assignment.calendar().map(UUID::toString).orElse(null));
    }

    public static List<AssignmentResponse> from(List<Assignment> assignments) {
        return assignments.stream().map(AssignmentResponse::from).toList();
    }
}
