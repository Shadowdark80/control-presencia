package software.ulpgc.attendance.employee.infrastructure.adapters.http;

import io.javalin.Javalin;
import software.ulpgc.attendance.employee.architecture.dtos.CreateTeamRequest;
import software.ulpgc.attendance.employee.architecture.dtos.TeamResponse;
import software.ulpgc.attendance.employee.architecture.ports.in.TeamService;

public class TeamController {
    private final TeamService teams;
    private final JsonReplies json;

    TeamController(TeamService teams, JsonReplies json) {
        this.teams = teams;
        this.json = json;
    }

    public void register(Javalin app) {
        app.post("/api/teams", ctx -> json.reply(ctx, 201, TeamResponse.from(teams.create(json.read(ctx, CreateTeamRequest.class).requiredName()))));
        app.get("/api/teams", ctx -> json.reply(ctx, 200, TeamResponse.from(teams.list())));
        app.get("/api/teams/{id}", ctx -> json.reply(ctx, 200, TeamResponse.from(teams.get(ctx.pathParam("id")))));
        app.put("/api/teams/{id}/members/{employeeId}",
                ctx -> json.reply(ctx, 200, TeamResponse.from(teams.addMember(ctx.pathParam("id"), ctx.pathParam("employeeId")))));
        app.delete("/api/teams/{id}/members/{employeeId}",
                ctx -> json.reply(ctx, 200, TeamResponse.from(teams.removeMember(ctx.pathParam("id"), ctx.pathParam("employeeId")))));
    }
}
