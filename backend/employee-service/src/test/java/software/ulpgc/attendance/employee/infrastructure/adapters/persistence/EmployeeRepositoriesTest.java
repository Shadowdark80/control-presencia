package software.ulpgc.attendance.employee.infrastructure.adapters.persistence;

import org.junit.jupiter.api.Test;
import software.ulpgc.attendance.employee.architecture.model.Employee;
import software.ulpgc.attendance.employee.architecture.model.Team;
import software.ulpgc.attendance.employee.architecture.ports.out.EmployeeRepositoryPort;
import software.ulpgc.attendance.employee.architecture.ports.out.TeamRepositoryPort;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class EmployeeRepositoriesTest {
    private static final Instant NOW = Instant.parse("2026-12-13T16:00:00Z");
    private static final int DEMO_EMPLOYEES = 6;
    private static final int DEMO_TEAMS = 3;
    private final Employee ana = Employee.hireNewEmployee(UUID.randomUUID(), "TEST-001", "Ana", NOW);
    private final Database database = new Database("jdbc:h2:mem:" + UUID.randomUUID() + ";MODE=PostgreSQL;DB_CLOSE_DELAY=-1", "sa", "");

    @Test
    void in_memory_repositories_save_and_find() {
        assertSavesAndFinds(new InMemoryEmployeeRepository(), 0);
        assertTeamsSaveAndFind(new InMemoryEmployeeRepository(), new InMemoryTeamRepository(), 0);
    }

    @Test
    void jdbc_repositories_save_and_find() {
        assertSavesAndFinds(new JdbcEmployeeRepository(database), DEMO_EMPLOYEES);
        assertTeamsSaveAndFind(new JdbcEmployeeRepository(database), new JdbcTeamRepository(database), DEMO_TEAMS);
    }

    @Test
    void jdbc_repositories_load_the_fictitious_demo_data_once() {
        new JdbcEmployeeRepository(database);
        JdbcEmployeeRepository employees = new JdbcEmployeeRepository(database);
        JdbcTeamRepository teams = new JdbcTeamRepository(database);
        assertEquals(DEMO_EMPLOYEES, employees.findAll().size());
        assertEquals(List.of("Hospital", "Oficina", "Restaurante"), teams.findAll().stream().map(Team::name).toList());
        UUID nurse = employees.findByCode("EMP-005").orElseThrow().id();
        assertEquals(List.of("Hospital"), teams.findByMember(nurse).stream().map(Team::name).toList());
    }

    @Test
    void jdbc_repository_survives_a_restart() {
        new JdbcEmployeeRepository(database).save(ana);
        assertEquals(Optional.of(ana), new JdbcEmployeeRepository(database).findByCode("test-001"));
    }

    @Test
    void jdbc_repository_enforces_unique_codes() {
        JdbcEmployeeRepository repository = new JdbcEmployeeRepository(database);
        repository.save(ana);
        Employee clone = Employee.hireNewEmployee(UUID.randomUUID(), "test-001", "Otra", NOW);
        assertThrows(RuntimeException.class, () -> repository.save(clone));
    }

    @Test
    void database_failures_are_reported() {
        Database broken = new Database("jdbc:h2:mem:broken;IFEXISTS=TRUE", "sa", "");
        RuntimeException error = assertThrows(RuntimeException.class, () -> new JdbcEmployeeRepository(broken));
        assertTrue(error.getMessage().startsWith("Database error"));
    }

    private void assertSavesAndFinds(EmployeeRepositoryPort repository, int alreadyStored) {
        repository.save(ana);
        assertEquals(Optional.of(ana), repository.findById(ana.id()));
        assertEquals(Optional.of(ana), repository.findByCode("test-001"));
        assertEquals(alreadyStored + 1, repository.findAll().size());
        repository.save(ana.deactivate());
        assertFalse(repository.findById(ana.id()).orElseThrow().active());
        assertEquals(Optional.empty(), repository.findById(UUID.randomUUID()));
        assertEquals(Optional.empty(), repository.findByCode("NOBODY"));
    }

    private void assertTeamsSaveAndFind(EmployeeRepositoryPort employees, TeamRepositoryPort teams, int alreadyStored) {
        employees.save(ana);
        Team team = Team.createNewTeam(UUID.randomUUID(), "Pruebas", NOW).withMember(ana.id());
        teams.save(team);
        assertEquals(Optional.of(team), teams.findById(team.id()));
        assertEquals(Optional.of(team), teams.findByName("PRUEBAS"));
        assertEquals(List.of(team), teams.findByMember(ana.id()));
        assertEquals(alreadyStored + 1, teams.findAll().size());
        teams.save(team.withoutMember(ana.id()));
        assertEquals(Set.of(), teams.findById(team.id()).orElseThrow().members());
        assertEquals(List.of(), teams.findByMember(ana.id()));
        assertEquals(Optional.empty(), teams.findById(UUID.randomUUID()));
    }
}
