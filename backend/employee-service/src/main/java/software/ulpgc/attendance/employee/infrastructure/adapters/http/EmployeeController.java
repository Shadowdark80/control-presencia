package software.ulpgc.attendance.employee.infrastructure.adapters.http;

import io.javalin.Javalin;
import io.javalin.http.Context;
import software.ulpgc.attendance.employee.architecture.dtos.CreateEmployeeRequest;
import software.ulpgc.attendance.employee.architecture.dtos.EmployeeResponse;
import software.ulpgc.attendance.employee.architecture.dtos.TeamResponse;
import software.ulpgc.attendance.employee.architecture.ports.in.EmployeeService;
import software.ulpgc.attendance.employee.architecture.ports.in.TeamService;

public class EmployeeController {
    private final EmployeeService employees;
    private final TeamService teams;
    private final JsonReplies json;

    EmployeeController(EmployeeService employees, TeamService teams, JsonReplies json) {
        this.employees = employees;
        this.teams = teams;
        this.json = json;
    }

    public void register(Javalin app) {
        app.post("/api/employees", this::create);
        app.get("/api/employees", this::listOrFindByCode);
        app.get("/api/employees/{id}", ctx -> json.reply(ctx, 200, EmployeeResponse.from(employees.get(ctx.pathParam("id")))));
        app.post("/api/employees/{id}/deactivation", ctx -> json.reply(ctx, 200, EmployeeResponse.from(employees.deactivate(ctx.pathParam("id")))));
        app.get("/api/employees/{id}/teams", ctx -> json.reply(ctx, 200, TeamResponse.from(teams.teamsOf(ctx.pathParam("id")))));
    }

    private void create(Context ctx) {
        CreateEmployeeRequest request = json.read(ctx, CreateEmployeeRequest.class);
        json.reply(ctx, 201, EmployeeResponse.from(employees.register(request.requiredCode(), request.requiredFullName())));
    }

    private void listOrFindByCode(Context ctx) {
        String code = ctx.queryParam("code");
        Object body = code == null ? EmployeeResponse.from(employees.list()) : EmployeeResponse.from(employees.findByCode(code));
        json.reply(ctx, 200, body);
    }
}
