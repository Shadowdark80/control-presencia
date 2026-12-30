package software.ulpgc.attendance.authentication.infrastructure.adapters.http.commands;

import software.ulpgc.attendance.authentication.architecture.dtos.LoginRequest;
import software.ulpgc.attendance.authentication.architecture.dtos.SessionResponse;
import software.ulpgc.attendance.authentication.infrastructure.adapters.http.Command;
import software.ulpgc.attendance.authentication.infrastructure.adapters.http.Input;
import software.ulpgc.attendance.authentication.infrastructure.adapters.http.Output;
import software.ulpgc.attendance.authentication.infrastructure.adapters.http.Services;

public record LoginCommand(Services services, Input input, Output output) implements Command {

    @Override
    public void execute() {
        LoginRequest request = input.body(LoginRequest.class);
        output.reply(200, SessionResponse.from(services.login().login(request.requiredUsername(), request.requiredPassword())));
    }
}
