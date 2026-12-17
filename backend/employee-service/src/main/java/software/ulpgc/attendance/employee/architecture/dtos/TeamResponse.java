package software.ulpgc.attendance.employee.architecture.dtos;

import software.ulpgc.attendance.employee.architecture.model.Team;

import java.util.List;
import java.util.UUID;

public record TeamResponse(String id, String name, List<String> members, String createdAt) {

    public static TeamResponse from(Team team) {
        List<String> members = team.members().stream().map(UUID::toString).sorted().toList();
        return new TeamResponse(team.id().toString(), team.name(), members, team.createdAt().toString());
    }

    public static List<TeamResponse> from(List<Team> teams) {
        return teams.stream().map(TeamResponse::from).toList();
    }
}
