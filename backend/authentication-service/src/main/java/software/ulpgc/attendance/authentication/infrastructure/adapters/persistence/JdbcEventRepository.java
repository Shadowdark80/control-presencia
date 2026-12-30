package software.ulpgc.attendance.authentication.infrastructure.adapters.persistence;

import software.ulpgc.attendance.authentication.architecture.model.AuthenticationEvent;
import software.ulpgc.attendance.authentication.architecture.model.AuthenticationEventType;
import software.ulpgc.attendance.authentication.architecture.model.Username;
import software.ulpgc.attendance.authentication.architecture.ports.out.EventRepositoryPort;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

public class JdbcEventRepository implements EventRepositoryPort {
    private static final String INSERT = "INSERT INTO authentication_events (type, username, occurred_at) VALUES (?, ?, ?)";
    private static final String LATEST = "SELECT type, username, occurred_at FROM authentication_events ORDER BY id DESC LIMIT ?";

    private final Database database;

    public JdbcEventRepository(Database database) {
        this.database = database;
    }

    @Override
    public void save(AuthenticationEvent event) {
        Sql insert = Sql.of(INSERT).with(event.type().name()).with(event.username().value())
                .with(event.occurredAt().atOffset(ZoneOffset.UTC));
        database.inTransaction(insert::update);
    }

    @Override
    public List<AuthenticationEvent> findLatest(int limit) {
        return database.inTransaction(connection -> Sql.of(LATEST).with(limit).query(connection, JdbcEventRepository::toEvent));
    }

    private static AuthenticationEvent toEvent(ResultSet row) throws SQLException {
        return new AuthenticationEvent(AuthenticationEventType.valueOf(row.getString("type")),
                new Username(row.getString("username")), row.getObject("occurred_at", OffsetDateTime.class).toInstant());
    }
}
