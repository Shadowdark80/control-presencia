package software.ulpgc.attendance.schedule.architecture.domain;

import software.ulpgc.attendance.schedule.architecture.model.AssigneeType;
import software.ulpgc.attendance.schedule.architecture.model.Assignment;
import software.ulpgc.attendance.schedule.architecture.model.EmployeeStatus;
import software.ulpgc.attendance.schedule.architecture.ports.in.AssignmentService;
import software.ulpgc.attendance.schedule.architecture.ports.in.CalendarService;
import software.ulpgc.attendance.schedule.architecture.ports.in.ScheduleService;
import software.ulpgc.attendance.schedule.architecture.ports.out.AssignmentRepositoryPort;
import software.ulpgc.attendance.schedule.architecture.ports.out.EmployeeDirectoryPort;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.UUID;
import java.util.function.Supplier;

public class AssignmentUseCase implements AssignmentService {
    private final AssignmentRepositoryPort repository;
    private final ScheduleService schedules;
    private final CalendarService calendars;
    private final EmployeeDirectoryPort directory;
    private final Supplier<UUID> idGenerator;

    public AssignmentUseCase(AssignmentRepositoryPort repository, ScheduleService schedules, CalendarService calendars,
                             EmployeeDirectoryPort directory, Supplier<UUID> idGenerator) {
        this.repository = repository;
        this.schedules = schedules;
        this.calendars = calendars;
        this.directory = directory;
        this.idGenerator = idGenerator;
    }

    @Override
    public Assignment assign(AssigneeType assigneeType, String assigneeId, String scheduleId, LocalDate validFrom,
                             LocalDate validTo, String calendarId) {
        Objects.requireNonNull(assigneeType, "assigneeType is required.");
        UUID assignee = Ids.parse(assigneeId, "assigneeId");
        UUID schedule = schedules.get(scheduleId).id();
        UUID calendar = calendarId == null ? null : calendars.get(calendarId).id();
        Assignment assignment = new Assignment(idGenerator.get(), assigneeType, assignee, schedule, validFrom, validTo, calendar);
        requireAssignable(assigneeType, assignee);
        requireNoOverlap(assignment);
        repository.save(assignment);
        return assignment;
    }

    @Override
    public Assignment get(String assignmentId) {
        UUID id = Ids.parse(assignmentId, "Assignment id");
        return repository.findById(id).orElseThrow(() -> new NoSuchElementException("Assignment " + assignmentId + " does not exist."));
    }

    @Override
    public List<Assignment> list() {
        return repository.findAll();
    }

    @Override
    public List<Assignment> listFor(String assigneeId) {
        return repository.findByAssignee(Ids.parse(assigneeId, "assigneeId"));
    }

    @Override
    public Assignment end(String assignmentId, LocalDate lastDay) {
        Assignment ended = get(assignmentId).endOn(lastDay);
        repository.save(ended);
        return ended;
    }

    private void requireAssignable(AssigneeType type, UUID assignee) {
        if (type == AssigneeType.TEAM) {
            if (!directory.teamExists(assignee)) throw new NoSuchElementException("Team " + assignee + " does not exist.");
            return;
        }
        EmployeeStatus status = directory.statusOf(assignee);
        if (status == EmployeeStatus.NOT_FOUND) throw new NoSuchElementException("Employee " + assignee + " does not exist.");
        if (status == EmployeeStatus.INACTIVE)
            throw new IllegalStateException("Employee " + assignee + " is inactive and cannot get a schedule.");
    }

    private void requireNoOverlap(Assignment assignment) {
        repository.findByAssignee(assignment.assigneeId()).stream()
                .filter(assignment::overlaps)
                .findFirst()
                .ifPresent(other -> {
                    throw new IllegalStateException("The " + assignment.assigneeType().name().toLowerCase()
                            + " already has the assignment " + other.id() + " from " + other.validFrom() + " that overlaps this one.");
                });
    }
}
