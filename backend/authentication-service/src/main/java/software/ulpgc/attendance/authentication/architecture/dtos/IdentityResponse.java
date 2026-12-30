package software.ulpgc.attendance.authentication.architecture.dtos;

import software.ulpgc.attendance.authentication.architecture.model.Identity;

public record IdentityResponse(String employeeId, String username, String role) {

    public static IdentityResponse from(Identity identity) {
        return new IdentityResponse(identity.employeeId().toString(), identity.username().value(), identity.role().name());
    }
}
