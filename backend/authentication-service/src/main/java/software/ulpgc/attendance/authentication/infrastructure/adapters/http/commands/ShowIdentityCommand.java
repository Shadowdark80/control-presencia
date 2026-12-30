package software.ulpgc.attendance.authentication.infrastructure.adapters.http.commands;

import software.ulpgc.attendance.authentication.architecture.dtos.IdentityResponse;
import software.ulpgc.attendance.authentication.infrastructure.adapters.http.Command;
import software.ulpgc.attendance.authentication.infrastructure.adapters.http.Input;
import software.ulpgc.attendance.authentication.infrastructure.adapters.http.Output;
import software.ulpgc.attendance.authentication.infrastructure.adapters.http.Services;

public record ShowIdentityCommand(Services services, Input input, Output output) implements Command {

    @Override
    public void execute() {
        output.reply(200, IdentityResponse.from(services.identities().identify(input.token())));
    }
}
