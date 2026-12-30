package software.ulpgc.attendance.authentication.architecture.dtos;

import software.ulpgc.attendance.authentication.architecture.model.Role;

public record RoleRequest(String role) {

    public Role requiredRole() {
        return Required.role(role);
    }
}
