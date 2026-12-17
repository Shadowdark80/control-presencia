package software.ulpgc.attendance.employee.architecture.ports.out;

import software.ulpgc.attendance.employee.architecture.model.Team;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TeamRepositoryPort {
    void save(Team team);

    Optional<Team> findById(UUID teamId);

    Optional<Team> findByName(String name);

    List<Team> findAll();

    List<Team> findByMember(UUID employeeId);
}
