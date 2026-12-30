package software.ulpgc.attendance.authentication.architecture.dtos;

import software.ulpgc.attendance.authentication.architecture.model.AuthenticationEvent;

import java.util.List;

public record EventResponse(String type, String username, String occurredAt) {

    public static EventResponse from(AuthenticationEvent event) {
        return new EventResponse(event.type().name(), event.username().value(), event.occurredAt().toString());
    }

    public static List<EventResponse> from(List<AuthenticationEvent> events) {
        return events.stream().map(EventResponse::from).toList();
    }
}
