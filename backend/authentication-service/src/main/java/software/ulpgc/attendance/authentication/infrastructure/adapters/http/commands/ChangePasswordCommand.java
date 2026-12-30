package software.ulpgc.attendance.authentication.infrastructure.adapters.http.commands;

import software.ulpgc.attendance.authentication.architecture.dtos.IdentityResponse;
import software.ulpgc.attendance.authentication.architecture.dtos.PasswordRequest;
import software.ulpgc.attendance.authentication.architecture.model.Identity;
import software.ulpgc.attendance.authentication.infrastructure.adapters.http.Command;
import software.ulpgc.attendance.authentication.infrastructure.adapters.http.Input;
import software.ulpgc.attendance.authentication.infrastructure.adapters.http.Output;
import software.ulpgc.attendance.authentication.infrastructure.adapters.http.Services;

public record ChangePasswordCommand(Services services, Input input, Output output) implements Command {

    @Override
    public void execute() {
        Identity author = services.identities().identify(input.token());
        PasswordRequest request = input.body(PasswordRequest.class);
        services.passwords().changePassword(author, request.requiredCurrent(), request.requiredNew());
        output.reply(200, IdentityResponse.from(author));
    }
}
