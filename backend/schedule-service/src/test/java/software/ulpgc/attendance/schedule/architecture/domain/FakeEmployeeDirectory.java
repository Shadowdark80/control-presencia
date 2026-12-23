package software.ulpgc.attendance.schedule.architecture.domain;

import software.ulpgc.attendance.schedule.architecture.model.EmployeeStatus;
import software.ulpgc.attendance.schedule.architecture.ports.out.EmployeeDirectoryPort;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class FakeEmployeeDirectory implements EmployeeDirectoryPort {
    private final Map<UUID, EmployeeStatus> employees = new HashMap<>();
    private final Map<UUID, Set<UUID>> members = new HashMap<>();

    public FakeEmployeeDirectory withEmployee(UUID employeeId, EmployeeStatus status) {
        employees.put(employeeId, status);
        return this;
    }

    public FakeEmployeeDirectory withTeam(UUID teamId, UUID... employeeIds) {
        members.put(teamId, Set.of(employeeIds));
        return this;
    }

    @Override
    public EmployeeStatus statusOf(UUID employeeId) {
        return employees.getOrDefault(employeeId, EmployeeStatus.NOT_FOUND);
    }

    @Override
    public boolean teamExists(UUID teamId) {
        return members.containsKey(teamId);
    }

    @Override
    public Set<UUID> teamsOf(UUID employeeId) {
        Set<UUID> teams = new HashSet<>();
        members.forEach((team, employeeIds) -> {
            if (employeeIds.contains(employeeId)) teams.add(team);
        });
        return teams;
    }
}
