package software.ulpgc.attendance.employee.architecture.domain;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.employee.architecture.model.Employee;
import software.ulpgc.attendance.employee.architecture.model.Team;
import software.ulpgc.attendance.employee.infrastructure.adapters.persistence.InMemoryEmployeeRepository;
import software.ulpgc.attendance.employee.infrastructure.adapters.persistence.InMemoryTeamRepository;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TeamUseCaseTest {
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-13T16:00:00Z"), ZoneOffset.UTC);
    private final Deque<UUID> ids = new ArrayDeque<>(List.of(id(1), id(2), id(3), id(4)));
    private final EmployeeUseCase employees = new EmployeeUseCase(new InMemoryEmployeeRepository(), ids::pop, CLOCK);
    private final TeamUseCase teams = new TeamUseCase(new InMemoryTeamRepository(), employees, ids::pop, CLOCK);

    @Test
    void creates_teams_with_unique_names_ignoring_case() {
        Team team = teams.create("Oficina");
        assertEquals(Team.createNewTeam(id(1), "Oficina", CLOCK.instant()), team);
        assertEquals(team, teams.get(id(1).toString()));
        assertEquals(List.of(team), teams.list());
        assertThrows(IllegalStateException.class, () -> teams.create("OFICINA"));
    }

    @Test
    void adds_and_removes_members() {
        Team team = teams.create("Oficina");
        Employee ana = employees.register("EMP-001", "Persona Oficina 1");
        assertEquals(Set.of(ana.id()), teams.addMember(team.id().toString(), ana.id().toString()).members());
        assertEquals(List.of(teams.get(team.id().toString())), teams.teamsOf(ana.id().toString()));
        assertEquals(Set.of(), teams.removeMember(team.id().toString(), ana.id().toString()).members());
        assertEquals(List.of(), teams.teamsOf(ana.id().toString()));
    }

    @Test
    void inactive_employees_cannot_join_a_team() {
        Team team = teams.create("Oficina");
        Employee ana = employees.register("EMP-001", "Persona Oficina 1");
        employees.deactivate(ana.id().toString());
        assertThrows(IllegalStateException.class, () -> teams.addMember(team.id().toString(), ana.id().toString()));
    }

    @Test
    void reports_missing_teams_employees_and_members() {
        Team team = teams.create("Oficina");
        Employee ana = employees.register("EMP-001", "Persona Oficina 1");
        String missing = UUID.randomUUID().toString();
        assertThrows(NoSuchElementException.class, () -> teams.get(missing));
        assertThrows(NoSuchElementException.class, () -> teams.addMember(missing, ana.id().toString()));
        assertThrows(NoSuchElementException.class, () -> teams.addMember(team.id().toString(), missing));
        assertThrows(NoSuchElementException.class, () -> teams.removeMember(team.id().toString(), ana.id().toString()));
        assertThrows(NoSuchElementException.class, () -> teams.teamsOf(missing));
    }

    @Test
    void rejects_incomplete_or_malformed_data() {
        assertThrows(NullPointerException.class, () -> teams.create(null));
        assertThrows(NullPointerException.class, () -> teams.get(null));
        assertThrows(IllegalArgumentException.class, () -> teams.get("not-a-uuid"));
    }

    private static UUID id(int n) {
        return UUID.fromString("00000000-0000-0000-0000-%012d".formatted(n));
    }
}
