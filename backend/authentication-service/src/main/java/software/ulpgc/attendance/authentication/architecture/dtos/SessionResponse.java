package software.ulpgc.attendance.authentication.architecture.dtos;

import software.ulpgc.attendance.authentication.architecture.model.Session;

public record SessionResponse(String token, String expiresAt, IdentityResponse account) {

    public static SessionResponse from(Session session) {
        return new SessionResponse(session.token(), session.expiresAt().toString(), IdentityResponse.from(session.identity()));
    }
}
