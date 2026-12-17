package software.ulpgc.attendance.employee.infrastructure.adapters.persistence;

import software.ulpgc.attendance.employee.architecture.model.Team;
import software.ulpgc.attendance.employee.architecture.ports.out.TeamRepositoryPort;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class InMemoryTeamRepository implements TeamRepositoryPort {
    private final Map<UUID, Team> teams = new ConcurrentHashMap<>();

    @Override
    public void save(Team team) {
        teams.put(team.id(), team);
    }

    @Override
    public Optional<Team> findById(UUID teamId) {
        return Optional.ofNullable(teams.get(teamId));
    }

    @Override
    public Optional<Team> findByName(String name) {
        return teams.values().stream()
                .filter(team -> team.normalizedName().equals(Team.normalize(name)))
                .findFirst();
    }

    @Override
    public List<Team> findAll() {
        return teams.values().stream().sorted(Comparator.comparing(Team::normalizedName)).toList();
    }

    @Override
    public List<Team> findByMember(UUID employeeId) {
        return findAll().stream().filter(team -> team.teamHasMember(employeeId)).toList();
    }
}
