package software.ulpgc.attendance.authentication.architecture.dtos;

import software.ulpgc.attendance.authentication.architecture.model.Password;
import software.ulpgc.attendance.authentication.architecture.model.Username;

public record LoginRequest(String username, String password) {

    public Username requiredUsername() {
        return new Username(username);
    }

    public Password requiredPassword() {
        return new Password(password);
    }
}
