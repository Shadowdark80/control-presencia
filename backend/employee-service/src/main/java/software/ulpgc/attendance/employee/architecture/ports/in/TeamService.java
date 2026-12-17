package software.ulpgc.attendance.employee.architecture.ports.in;

import software.ulpgc.attendance.employee.architecture.model.Team;

import java.util.List;

public interface TeamService {
    Team create(String name);

    Team get(String teamId);

    List<Team> list();

    Team addMember(String teamId, String employeeId);

    Team removeMember(String teamId, String employeeId);

    List<Team> teamsOf(String employeeId);
}
