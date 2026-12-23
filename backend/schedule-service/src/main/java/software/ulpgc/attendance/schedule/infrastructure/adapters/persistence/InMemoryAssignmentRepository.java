package software.ulpgc.attendance.schedule.infrastructure.adapters.persistence;

import software.ulpgc.attendance.schedule.architecture.model.Assignment;
import software.ulpgc.attendance.schedule.architecture.ports.out.AssignmentRepositoryPort;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryAssignmentRepository implements AssignmentRepositoryPort {
    private final Map<UUID, Assignment> assignments = new ConcurrentHashMap<>();

    @Override
    public void save(Assignment assignment) {
        assignments.put(assignment.id(), assignment);
    }

    @Override
    public Optional<Assignment> findById(UUID assignmentId) {
        return Optional.ofNullable(assignments.get(assignmentId));
    }

    @Override
    public List<Assignment> findAll() {
        return assignments.values().stream().sorted(Comparator.comparing(Assignment::validFrom).thenComparing(Assignment::id)).toList();
    }

    @Override
    public List<Assignment> findByAssignee(UUID assigneeId) {
        return findAll().stream().filter(assignment -> assignment.assigneeId().equals(assigneeId)).toList();
    }
}
