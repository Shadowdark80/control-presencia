package software.ulpgc.attendance.authentication.architecture.dtos;

import software.ulpgc.attendance.authentication.architecture.model.Password;

public record PasswordRequest(String currentPassword, String newPassword) {

    public Password requiredCurrent() {
        return new Password(Required.value(currentPassword, "currentPassword"));
    }

    public Password requiredNew() {
        return Password.createNewPassword(Required.value(newPassword, "newPassword"));
    }
}
