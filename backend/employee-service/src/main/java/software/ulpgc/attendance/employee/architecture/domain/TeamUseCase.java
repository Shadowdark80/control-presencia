package software.ulpgc.attendance.employee.architecture.domain;

import software.ulpgc.attendance.employee.architecture.model.Employee;
import software.ulpgc.attendance.employee.architecture.model.Team;
import software.ulpgc.attendance.employee.architecture.ports.in.EmployeeService;
import software.ulpgc.attendance.employee.architecture.ports.in.TeamService;
import software.ulpgc.attendance.employee.architecture.ports.out.TeamRepositoryPort;

import java.time.Clock;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

public class TeamUseCase implements TeamService {
    private final TeamRepositoryPort repository;
    private final EmployeeService employees;
    private final Supplier<UUID> idGenerator;
    private final Clock clock;

    public TeamUseCase(TeamRepositoryPort repository, EmployeeService employees, Supplier<UUID> idGenerator, Clock clock) {
        this.repository = repository;
        this.employees = employees;
        this.idGenerator = idGenerator;
        this.clock = clock;
    }

    @Override
    public Team create(String name) {
        Team team = Team.createNewTeam(idGenerator.get(), name, clock.instant().truncatedTo(ChronoUnit.MICROS));
        requireFree(team.name());
        repository.save(team);
        return team;
    }

    @Override
    public Team get(String teamId) {
        UUID id = Ids.parse(teamId, "Team id");
        return repository.findById(id).orElseThrow(() -> new NoSuchElementException("Team " + teamId + " does not exist."));
    }

    @Override
    public List<Team> list() {
        return repository.findAll();
    }

    @Override
    public Team addMember(String teamId, String employeeId) {
        Employee employee = employees.get(employeeId);
        if (!employee.active())
            throw new IllegalStateException("Employee " + employee.code() + " is inactive and cannot join a team.");
        return update(teamId, team -> team.withMember(employee.id()));
    }

    @Override
    public Team removeMember(String teamId, String employeeId) {
        UUID member = employees.get(employeeId).id();
        return update(teamId, team -> team.withoutMember(member));
    }

    @Override
    public List<Team> teamsOf(String employeeId) {
        return repository.findByMember(employees.get(employeeId).id());
    }

    private Team update(String teamId, UnaryOperator<Team> change) {
        Team updated = change.apply(get(teamId));
        repository.save(updated);
        return updated;
    }

    private void requireFree(String name) {
        repository.findByName(name).ifPresent(taken -> {
            throw new IllegalStateException("Team name '" + taken.name() + "' is already taken.");
        });
    }
}
