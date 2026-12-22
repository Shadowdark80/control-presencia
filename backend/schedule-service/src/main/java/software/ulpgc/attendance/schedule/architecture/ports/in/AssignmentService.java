package software.ulpgc.attendance.schedule.architecture.ports.in;

import software.ulpgc.attendance.schedule.architecture.model.AssigneeType;
import software.ulpgc.attendance.schedule.architecture.model.Assignment;

import java.time.LocalDate;
import java.util.List;

public interface AssignmentService {
    Assignment assign(AssigneeType assigneeType, String assigneeId, String scheduleId, LocalDate validFrom,
                      LocalDate validTo, String calendarId);

    Assignment get(String assignmentId);

    List<Assignment> list();

    List<Assignment> listFor(String assigneeId);

    Assignment end(String assignmentId, LocalDate lastDay);
}
