package software.ulpgc.attendance.schedule.architecture.ports.out;

import software.ulpgc.attendance.schedule.architecture.model.Assignment;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AssignmentRepositoryPort {
    void save(Assignment assignment);

    Optional<Assignment> findById(UUID assignmentId);

    List<Assignment> findAll();

    List<Assignment> findByAssignee(UUID assigneeId);
}
