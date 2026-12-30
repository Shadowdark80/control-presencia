package software.ulpgc.attendance.authentication.infrastructure.adapters.http.commands;

import software.ulpgc.attendance.authentication.architecture.dtos.AccountResponse;
import software.ulpgc.attendance.authentication.architecture.dtos.RoleRequest;
import software.ulpgc.attendance.authentication.architecture.model.Identity;
import software.ulpgc.attendance.authentication.architecture.model.Role;
import software.ulpgc.attendance.authentication.infrastructure.adapters.http.Command;
import software.ulpgc.attendance.authentication.infrastructure.adapters.http.Input;
import software.ulpgc.attendance.authentication.infrastructure.adapters.http.Output;
import software.ulpgc.attendance.authentication.infrastructure.adapters.http.Services;

import java.util.UUID;

public record ChangeRoleCommand(Services services, Input input, Output output) implements Command {

    @Override
    public void execute() {
        Identity author = services.identities().identify(input.token());
        UUID employeeId = UUID.fromString(input.param("employeeId"));
        Role role = input.body(RoleRequest.class).requiredRole();
        output.reply(200, AccountResponse.from(services.accounts().changeRole(author, employeeId, role)));
    }
}
